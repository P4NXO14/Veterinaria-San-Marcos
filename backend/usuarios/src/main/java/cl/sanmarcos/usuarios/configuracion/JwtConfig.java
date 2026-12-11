package cl.sanmarcos.usuarios.configuracion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

@Configuration
public class JwtConfig {
    @Bean
    public SecretKey claveJwt(@Value("${SANMARCOS_JWT_SECRET:}") String secreto) {
        byte[] clave;
        if (secreto.isBlank()) {
            clave = new byte[32];
            new SecureRandom().nextBytes(clave);
        } else {
            clave = Base64.getDecoder().decode(secreto);
        }
        if (clave.length < 32) {
            throw new IllegalStateException("La clave JWT debe tener al menos 32 bytes");
        }
        return new SecretKeySpec(clave,"HmacSHA256");
    }

    @Bean
    public JwtEncoder jwtEncoder(SecretKey claveJwt) {
        return NimbusJwtEncoder.withSecretKey(claveJwt).algorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    public JwtDecoder jwtDecoder(SecretKey claveJwt) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(claveJwt).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("veterinaria-san-marcos"));
        return decoder;
    }
}
