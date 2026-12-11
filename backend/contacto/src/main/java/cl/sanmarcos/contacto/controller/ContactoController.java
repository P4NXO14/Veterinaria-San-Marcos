package cl.sanmarcos.contacto.controller;

import cl.sanmarcos.contacto.model.Contacto;
import cl.sanmarcos.contacto.service.AutorizacionContacto;
import cl.sanmarcos.contacto.service.ContactoService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/contactos")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Mensajes de contacto",description = "Gestion de consultas y respuestas de clientes")
public class ContactoController {
    private final ContactoService service;
    private final AutorizacionContacto autorizacion;

    public ContactoController(ContactoService service,AutorizacionContacto autorizacion) {
        this.service = service;
        this.autorizacion = autorizacion;
    }

    @Operation(summary = "Crear mensaje de contacto",description = "Operacion exclusiva para clientes registrados")
    @ApiResponse(responseCode = "201",description = "Mensaje creado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<Contacto> guardar(
        @RequestBody Contacto contacto,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        String correoCliente = autorizacion.exigirCliente(credenciales);
        contacto.setCorreoCuenta(correoCliente);

        Contacto guardado = service.guardar(contacto);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @Operation(summary = "Listar todos los mensajes",description = "Operacion exclusiva para administrador y recepcionista")
    @ApiResponse(responseCode = "200",description = "Mensajes obtenidos correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public List<Contacto> listar(
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        autorizacion.exigirPersonal(credenciales);
        return service.listar();
    }

    @Operation(summary = "Consultar mis mensajes",description = "Permite al cliente consultar sus propios mensajes")
    @ApiResponse(responseCode = "200",description = "Mensajes obtenidos correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/mis-mensajes")
    public List<Contacto> listarMisMensajes(
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        String correoCliente = autorizacion.exigirCliente(credenciales);
        return service.listarPorCuenta(correoCliente);
    }

    @Operation(summary = "Marcar mensaje como atendido")
    @ApiResponse(responseCode = "200",description = "Estado actualizado correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Mensaje no encontrado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Contacto atender(
        @PathVariable Long id,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        autorizacion.exigirPersonal(credenciales);
        return service.atender(id);
    }

    @Operation(summary = "Responder mensaje de contacto")
    @ApiResponse(responseCode = "200",description = "Respuesta guardada correctamente")
    @ApiResponse(responseCode = "400",description = "Respuesta invalida")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Mensaje no encontrado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}/respuesta")
    public Contacto responder(
        @PathVariable Long id,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales,
        @RequestBody RespuestaContactoRequest datos
    ) {
        String correoPersonal = autorizacion.exigirPersonal(credenciales);
        return service.responder(id,datos.respuesta(),correoPersonal);
    }

    @Operation(summary = "Eliminar mensaje de contacto")
    @ApiResponse(responseCode = "204",description = "Mensaje eliminado correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Mensaje no encontrado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable Long id,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        autorizacion.exigirPersonal(credenciales);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    public record RespuestaContactoRequest(String respuesta) {
    }
}