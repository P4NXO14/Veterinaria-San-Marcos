package cl.sanmarcos.usuarios.configuracion;

import cl.sanmarcos.usuarios.model.Usuario;
import cl.sanmarcos.usuarios.repository.UsuarioRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.BearerTokenErrors;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.util.List;
import java.util.Locale;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
public class Seguridad {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,UsuarioRepository repository) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(withDefaults())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/usuarios/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/usuarios/sesion").authenticated()
                .anyRequest().permitAll()
            )
            .oauth2ResourceServer(oauth -> oauth.jwt(config -> config.jwtAuthenticationConverter(jwt -> {
                Long id;
                try {
                    id = Long.parseLong(jwt.getSubject());
                } catch (NumberFormatException error) {
                    throw new OAuth2AuthenticationException(BearerTokenErrors.invalidToken("Identificador invalido"));
                }
                Usuario usuario = repository.findById(id)
                    .orElseThrow(() -> new OAuth2AuthenticationException(BearerTokenErrors.invalidToken("Usuario no encontrado")));
                if (!Boolean.TRUE.equals(usuario.getActivo())) {
                    throw new OAuth2AuthenticationException(BearerTokenErrors.invalidToken("Cuenta desactivada"));
                }
                String rol = "ROLE_" + usuario.getRol().toUpperCase(Locale.ROOT);
                return new JwtAuthenticationToken(jwt,List.of(new SimpleGrantedAuthority(rol)),usuario.getCorreo());
            })));

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository repository) {
        return correo -> {
            String normalizado = correo.trim().toLowerCase(Locale.ROOT);

            Usuario usuario = repository.findByCorreo(normalizado)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

            return User.withUsername(usuario.getCorreo())
                .password(usuario.getPasswordHash())
                .roles(usuario.getRol().toUpperCase(Locale.ROOT))
                .disabled(!Boolean.TRUE.equals(usuario.getActivo()))
                .build();
        };
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}