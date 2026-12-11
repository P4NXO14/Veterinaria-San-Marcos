package cl.sanmarcos.usuarios.controller;

import cl.sanmarcos.usuarios.dto.EditarPersonalRequest;
import cl.sanmarcos.usuarios.dto.EstadoPersonalRequest;
import cl.sanmarcos.usuarios.dto.LoginRequest;
import cl.sanmarcos.usuarios.dto.PersonalRequest;
import cl.sanmarcos.usuarios.dto.RegistroRequest;
import cl.sanmarcos.usuarios.model.Usuario;
import cl.sanmarcos.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Gestion de usuarios",description = "Administracion de clientes, personal y autenticacion")
public class UsuarioController {
    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @Operation(summary = "Registrar nuevo cliente")
    @ApiResponse(responseCode = "201",description = "Cliente registrado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "409",description = "RUT o correo ya registrado")
    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(@Valid @RequestBody RegistroRequest datos) {
        Usuario usuario = service.registrar(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @Operation(summary = "Iniciar sesion")
    @ApiResponse(responseCode = "200",description = "Sesion iniciada correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales incorrectas")
    @ApiResponse(responseCode = "403",description = "Cuenta desactivada")
    @PostMapping("/login")
    public ResponseEntity<Usuario> iniciarSesion(@Valid @RequestBody LoginRequest datos) {
        Usuario usuario = service.iniciarSesion(datos);
        return ResponseEntity.ok(usuario);
    }

    @Operation(summary = "Listar todos los usuarios")
    @ApiResponse(responseCode = "200",description = "Usuarios obtenidos correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/admin/usuarios")
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @Operation(summary = "Crear nuevo personal")
    @ApiResponse(responseCode = "201",description = "Personal creado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "409",description = "RUT o correo ya registrado")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping("/admin/personal")
    public ResponseEntity<Usuario> crearPersonal(@Valid @RequestBody PersonalRequest datos) {
        Usuario usuario = service.crearPersonal(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }

    @Operation(summary = "Actualizar datos del personal")
    @ApiResponse(responseCode = "200",description = "Personal actualizado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Usuario no encontrado")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/admin/personal/{id}")
    public ResponseEntity<Usuario> editarPersonal(
        @PathVariable Long id,
        @Valid @RequestBody EditarPersonalRequest datos
    ) {
        return ResponseEntity.ok(service.editarPersonal(id, datos));
    }

    @Operation(summary = "Activar o desactivar personal")
    @ApiResponse(responseCode = "200",description = "Estado actualizado correctamente")
    @ApiResponse(responseCode = "400",description = "Estado invalido")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Usuario no encontrado")
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/admin/personal/{id}/estado")
    public ResponseEntity<Usuario> cambiarEstado(
        @PathVariable Long id,
        @RequestBody EstadoPersonalRequest datos
    ) {
        if (datos.activo() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El estado activo es obligatorio");
        }

        return ResponseEntity.ok(service.cambiarEstado(id, datos.activo()));
    }

    @Operation(summary = "Eliminar cuenta del personal")
    @ApiResponse(responseCode = "204",description = "Personal eliminado correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Usuario no encontrado")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/admin/personal/{id}")
    public ResponseEntity<Void> eliminarPersonal(@PathVariable Long id) {
        service.eliminarPersonal(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Eliminar cuenta de cliente")
    @ApiResponse(responseCode = "204",description = "Cliente eliminado correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Usuario no encontrado")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/admin/clientes/{id}")
    public ResponseEntity<Void> eliminarCliente(@PathVariable Long id) {
        service.eliminarCliente(id);
        return ResponseEntity.noContent().build();
    }
}