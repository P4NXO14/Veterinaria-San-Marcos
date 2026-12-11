package cl.sanmarcos.farmacia.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpMethod;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AutorizacionPedidoTest {
    @Mock
    private RestTemplate cliente;

    private AutorizacionFarmacia autorizacion;

    @BeforeEach
    void configurar() {
        autorizacion = new AutorizacionFarmacia(cliente,"http://localhost:8081");
    }

    @Test
    void permitirClienteActivo() {
        configurarUsuario("cliente",true);

        String correo = autorizacion.exigirCliente(credenciales());

        assertEquals("cliente@gmail.com",correo);

        verify(cliente).exchange(
            eq("http://localhost:8081/api/usuarios/sesion"),
            eq(HttpMethod.GET),
            any(),
            eq(AutorizacionFarmacia.UsuarioRemoto.class)
        );
    }

    @Test
    void rechazarAdministrador() {
        configurarUsuario("admin",true);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> autorizacion.exigirCliente(credenciales())
        );

        assertEquals(HttpStatus.FORBIDDEN,error.getStatusCode());
    }

    @Test
    void rechazarRecepcionista() {
        configurarUsuario("recepcionista",true);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> autorizacion.exigirCliente(credenciales())
        );

        assertEquals(HttpStatus.FORBIDDEN,error.getStatusCode());
    }

    @Test
    void rechazarClienteInactivo() {
        configurarUsuario("cliente",false);

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> autorizacion.exigirCliente(credenciales())
        );

        assertEquals(HttpStatus.FORBIDDEN,error.getStatusCode());
    }

    @Test
    void rechazarSinAutenticacion() {
        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> autorizacion.exigirCliente(null)
        );

        assertEquals(HttpStatus.UNAUTHORIZED,error.getStatusCode());
        verifyNoInteractions(cliente);
    }

    @Test
    void rechazarTokenInvalido() {
        when(cliente.exchange(
            anyString(),eq(HttpMethod.GET),any(),eq(AutorizacionFarmacia.UsuarioRemoto.class)
        )).thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED));

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> autorizacion.exigirCliente(credenciales())
        );

        assertEquals(HttpStatus.UNAUTHORIZED,error.getStatusCode());
    }

    @Test
    void rechazarSiUsuariosEstaDesconectado() {
        when(cliente.exchange(
            anyString(),eq(HttpMethod.GET),any(),eq(AutorizacionFarmacia.UsuarioRemoto.class)
        )).thenThrow(new ResourceAccessException("Conexion rechazada"));

        ResponseStatusException error = assertThrows(
            ResponseStatusException.class,
            () -> autorizacion.exigirCliente(credenciales())
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE,error.getStatusCode());
    }

    private void configurarUsuario(String rol,boolean activo) {
        when(cliente.exchange(
            anyString(),eq(HttpMethod.GET),any(),eq(AutorizacionFarmacia.UsuarioRemoto.class)
        )).thenReturn(ResponseEntity.ok(
            new AutorizacionFarmacia.UsuarioRemoto("cliente@gmail.com",rol,activo)
        ));
    }

    private String credenciales() {
        return "Bearer token-de-prueba";
    }
}