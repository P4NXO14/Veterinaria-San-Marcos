package cl.sanmarcos.usuarios.controller;

import cl.sanmarcos.usuarios.dto.LoginRequest;
import cl.sanmarcos.usuarios.model.Usuario;
import cl.sanmarcos.usuarios.service.JwtService;
import cl.sanmarcos.usuarios.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Autenticacion JWT",description = "Generacion y validacion de tokens de acceso")
public class JwtController {
    private final UsuarioService usuarioService;
    private final JwtService jwtService;

    public JwtController(UsuarioService usuarioService,JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
    }

    @Operation(summary = "Iniciar sesion mediante JWT")
    @ApiResponse(responseCode = "200",description = "Token generado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales incorrectas")
    @ApiResponse(responseCode = "403",description = "Cuenta desactivada")
    @PostMapping("/login-jwt")
    public ResponseEntity<LoginJwtResponse> iniciarSesion(@Valid @RequestBody LoginRequest datos) {
        Usuario usuario = usuarioService.iniciarSesion(datos);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(new LoginJwtResponse(jwtService.generarToken(usuario),"Bearer",JwtService.DURACION,usuario));
    }

    @Operation(summary = "Consultar usuario autenticado")
    @ApiResponse(responseCode = "200",description = "Token valido")
    @ApiResponse(responseCode = "401",description = "Token invalido o expirado")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/sesion")
    public ResponseEntity<Usuario> validarSesion(Authentication autenticacion) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(usuarioService.obtenerPorCorreo(autenticacion.getName()));
    }

    public record LoginJwtResponse(String token,String tipo,int expiraEn,Usuario usuario) {
    }
}
