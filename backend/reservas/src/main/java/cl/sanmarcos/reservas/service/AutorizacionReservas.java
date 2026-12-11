package cl.sanmarcos.reservas.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;

@Service
public class AutorizacionReservas {
    private final RestTemplate cliente;
    private final String usuariosUrl;

    public AutorizacionReservas(@Value("${usuarios.url:http://localhost:8081}") String usuariosUrl) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(2000);
        this.cliente = new RestTemplate(factory);
        this.usuariosUrl = usuariosUrl;
    }

    public Identidad exigirUsuario(String autorizacion) {
        UsuarioRemoto usuario = consultarUsuario(autorizacion);

        if (!Boolean.TRUE.equals(usuario.activo())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Cuenta desactivada");
        }

        return new Identidad(
            normalizar(usuario.correo()),
            normalizar(usuario.rol()),
            (texto(usuario.nombre()) + " " + texto(usuario.apellidos())).trim()
        );
    }

    public Identidad exigirCliente(String autorizacion) {
        Identidad identidad = exigirUsuario(autorizacion);

        if (!identidad.rol().equals("cliente")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo los clientes pueden realizar esta operacion");
        }

        return identidad;
    }

    public Identidad exigirPersonal(String autorizacion) {
        Identidad identidad = exigirUsuario(autorizacion);

        if (!identidad.rol().equals("admin") && !identidad.rol().equals("recepcionista")) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Solo el personal puede administrar citas");
        }

        return identidad;
    }

    private UsuarioRemoto consultarUsuario(String autorizacion) {
        if (autorizacion == null || !autorizacion.startsWith("Bearer ") || autorizacion.substring(7).isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Debes iniciar sesion");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set(HttpHeaders.AUTHORIZATION,autorizacion);
            UsuarioRemoto usuario = cliente.exchange(
                usuariosUrl + "/api/usuarios/sesion",
                HttpMethod.GET,
                new HttpEntity<Void>(headers),
                UsuarioRemoto.class
            ).getBody();

            if (usuario == null || usuario.correo() == null || usuario.correo().isBlank()) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Usuarios no devolvio una respuesta valida");
            }

            return usuario;
        } catch (HttpClientErrorException error) {
            if (error.getStatusCode().value() == 401 || error.getStatusCode().value() == 400) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Sesion invalida o expirada");
            }
            if (error.getStatusCode().value() == 403) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Cuenta sin acceso");
            }
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"No se pudo verificar la cuenta");
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"El microservicio Usuarios no esta disponible");
        }
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    public record Identidad(String correo,String rol,String nombreCompleto) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record UsuarioRemoto(String correo,String nombre,String apellidos,String rol,Boolean activo) {
    }
}