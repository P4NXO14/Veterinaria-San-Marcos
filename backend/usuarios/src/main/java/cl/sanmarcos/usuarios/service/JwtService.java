package cl.sanmarcos.usuarios.service;

import cl.sanmarcos.usuarios.model.Usuario;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.util.UUID;

@Service
public class JwtService {
    public static final int DURACION = 3600;
    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("veterinaria-san-marcos")
            .subject(usuario.getId().toString())
            .issuedAt(ahora)
            .expiresAt(ahora.plusSeconds(DURACION))
            .id(UUID.randomUUID().toString())
            .claim("correo",usuario.getCorreo())
            .claim("rol",usuario.getRol())
            .build();
        return encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),claims)).getTokenValue();
    }
}
