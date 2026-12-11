package cl.sanmarcos.usuarios.service;

import cl.sanmarcos.usuarios.configuracion.JwtConfig;
import cl.sanmarcos.usuarios.model.Usuario;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {
    private final JwtConfig config = new JwtConfig();
    private final SecretKey clave = config.claveJwt("");
    private final JwtService service = new JwtService(config.jwtEncoder(clave));
    private final JwtDecoder decoder = config.jwtDecoder(clave);

    @Test
    void generaTokenValidoSinPassword() {
        Jwt jwt = decoder.decode(service.generarToken(usuario()));
        assertEquals("1",jwt.getSubject());
        assertEquals("admin@sanmarcos.com",jwt.getClaimAsString("correo"));
        assertEquals("admin",jwt.getClaimAsString("rol"));
        assertFalse(jwt.hasClaim("password"));
        assertFalse(jwt.hasClaim("passwordHash"));
        assertEquals(3600,jwt.getExpiresAt().getEpochSecond() - jwt.getIssuedAt().getEpochSecond());
    }

    @Test
    void rechazaFirmaConOtraClave() {
        JwtDecoder otroDecoder = config.jwtDecoder(config.claveJwt(""));
        assertThrows(JwtException.class,() -> otroDecoder.decode(service.generarToken(usuario())));
    }

    @Test
    void rechazaTokenAlterado() {
        String token = service.generarToken(usuario());
        String[] partes = token.split("\\.");
        String firma = partes[2];
        String alterado = partes[0] + "." + partes[1] + "." + (firma.startsWith("A") ? "B" : "A") + firma.substring(1);
        assertThrows(JwtException.class,() -> decoder.decode(alterado));
    }

    private Usuario usuario() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setCorreo("admin@sanmarcos.com");
        usuario.setRol("admin");
        return usuario;
    }
}
