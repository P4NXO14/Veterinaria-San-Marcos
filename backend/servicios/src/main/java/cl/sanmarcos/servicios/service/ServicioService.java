package cl.sanmarcos.servicios.service;

import cl.sanmarcos.servicios.dto.ServicioRequest;
import cl.sanmarcos.servicios.dto.ServicioResponse;
import cl.sanmarcos.servicios.model.Compatibilidad;
import cl.sanmarcos.servicios.model.Servicio;
import cl.sanmarcos.servicios.model.ServicioDestacado;
import cl.sanmarcos.servicios.repository.CompatibilidadRepository;
import cl.sanmarcos.servicios.repository.ServicioRepository;
import cl.sanmarcos.servicios.repository.ServicioDestacadoRepository;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ServicioService {
    private final ServicioRepository servicioRepository;
    private final CompatibilidadRepository compatibilidadRepository;
    private final ServicioDestacadoRepository destacadoRepository;
    private final AutorizacionServicios autorizacion;

    @Value("${reservas.url:http://localhost:8082}")
    private String reservasUrl;

    public ServicioService(ServicioRepository servicioRepository, CompatibilidadRepository compatibilidadRepository, ServicioDestacadoRepository destacadoRepository, AutorizacionServicios autorizacion) {
        this.servicioRepository = servicioRepository;
        this.compatibilidadRepository = compatibilidadRepository;
        this.destacadoRepository = destacadoRepository;
        this.autorizacion = autorizacion;
    }

    @Transactional
    public ServicioResponse crear(ServicioRequest datos,String credenciales) {
        autorizacion.exigirAdministrador(credenciales);

        String codigo = datos.codigo().trim().toUpperCase(Locale.ROOT);

        if (servicioRepository.findByCodigoIgnoreCase(codigo).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El codigo del servicio ya existe");
        }

        validarDuracion(datos.duracion());

        Servicio servicio = new Servicio();
        servicio.setCodigo(codigo);
        asignarDatos(servicio,datos);

        try {
            return convertir(servicioRepository.saveAndFlush(servicio));
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"No se pudo crear el servicio por un conflicto de datos");
        }
    }

    @Transactional
    public ServicioResponse actualizar(Long id,ServicioRequest datos,String credenciales) {
        autorizacion.exigirAdministrador(credenciales);

        Servicio servicio = obtenerPorId(id);
        String codigo = datos.codigo().trim().toUpperCase(Locale.ROOT);

        if (!servicio.getCodigo().equalsIgnoreCase(codigo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"No se puede modificar el codigo del servicio");
        }

        validarDuracion(datos.duracion());
        asignarDatos(servicio,datos);

        try {
            return convertir(servicioRepository.saveAndFlush(servicio));
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"No se pudo actualizar el servicio por un conflicto de datos");
        }
    }

    @Transactional
    public void eliminar(Long id,String credenciales) {
        autorizacion.exigirAdministrador(credenciales);

        Servicio servicio = obtenerPorId(id);
        String codigo = servicio.getCodigo();

        if (!compatibilidadRepository.findByServicioCodigoOrderByIdAsc(codigo).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El servicio tiene profesionales asociados");
        }

        if (destacadoRepository.existsById(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El servicio se encuentra destacado");
        }

        verificarReservas(codigo,credenciales);

        try {
            servicioRepository.delete(servicio);
            servicioRepository.flush();
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"El servicio tiene registros asociados");
        }
    }

    @Transactional(readOnly = true)
    public List<ServicioResponse> listar() {
        return servicioRepository.findAllByOrderByIdAsc().stream()
            .map(this::convertir)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<ServicioResponse> listarDestacados() {
        Set<String> codigos = destacadoRepository.findAll().stream()
            .map(ServicioDestacado::getCodigo)
            .collect(Collectors.toSet());

        return servicioRepository.findAllByOrderByIdAsc().stream()
            .filter(servicio -> codigos.contains(servicio.getCodigo()))
            .map(this::convertir)
            .toList();
    }

    @Transactional
    public void cambiarDestacado(String codigo,boolean destacar,String credenciales) {
        autorizacion.exigirAdministrador(credenciales);

        Servicio servicio = obtenerPorCodigo(codigo);
        String codigoReal = servicio.getCodigo();

        if (destacar && !destacadoRepository.existsById(codigoReal)) {
            if (destacadoRepository.count() >= 6) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Solo puedes destacar hasta 6 servicios");
            }

            destacadoRepository.save(new ServicioDestacado(codigoReal));
        } else if (!destacar && destacadoRepository.existsById(codigoReal)) {
            destacadoRepository.deleteById(codigoReal);
        }
    }

    @Transactional(readOnly = true)
    public ServicioResponse buscarPorId(Long id) {
        return convertir(obtenerPorId(id));
    }

    @Transactional(readOnly = true)
    public ServicioResponse buscarPorCodigo(String codigo) {
        return convertir(obtenerPorCodigo(codigo));
    }

    @Transactional(readOnly = true)
    public List<ServicioResponse> listarPorCategoria(String categoria) {
        if (categoria == null || categoria.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La categoria es obligatoria");
        }

        return servicioRepository.findByCategoriaIgnoreCaseOrderByIdAsc(categoria.trim()).stream()
            .map(this::convertir)
            .toList();
    }

    @Transactional(readOnly = true)
    public List<String> profesionalesCompatibles(String codigo) {
        Servicio servicio = obtenerPorCodigo(codigo);

        return compatibilidadRepository.findByServicioCodigoOrderByIdAsc(servicio.getCodigo()).stream()
            .map(Compatibilidad::getProfesionalCodigo)
            .toList();
    }

    private Servicio obtenerPorId(Long id) {
        return servicioRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Servicio no encontrado"));
    }

    private Servicio obtenerPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"El codigo es obligatorio");
        }

        String normalizado = codigo.trim().toUpperCase(Locale.ROOT);

        return servicioRepository.findByCodigoIgnoreCase(normalizado)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Servicio no encontrado"));
    }

    private void asignarDatos(Servicio servicio,ServicioRequest datos) {
        servicio.setCategoria(datos.categoria().trim());
        servicio.setNombre(datos.nombre().trim());
        servicio.setEspecie(datos.especie().trim());
        servicio.setDuracion(datos.duracion().trim());
        servicio.setPrecio(datos.precio());
        servicio.setObs(datos.obs().trim());
        servicio.setImagen(datos.imagen().trim());
    }

    private void verificarReservas(String codigo,String credenciales) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(2000);

        RestTemplate cliente = new RestTemplate(factory);
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.AUTHORIZATION,credenciales);

        ReservaRemota[] reservas;

        try {
            reservas = cliente.exchange(
                reservasUrl + "/api/citas",
                HttpMethod.GET,
                new HttpEntity<Void>(headers),
                ReservaRemota[].class
            ).getBody();
        } catch (RestClientException error) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"No se pudieron verificar las reservas asociadas");
        }

        if (reservas == null) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"No se pudieron verificar las reservas asociadas");
        }

        for (ReservaRemota reserva : reservas) {
            if (reserva == null || reserva.servicio() == null) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Respuesta de reservas invalida");
            }

            if (codigo.equalsIgnoreCase(reserva.servicio().trim())) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,"El servicio tiene reservas asociadas");
            }
        }
    }

    private void validarDuracion(String duracion) {
        try {
            calcularDuracionMinutos(duracion);
        } catch (IllegalStateException | ArithmeticException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"La duracion debe ser positiva y utilizar min o h");
        }
    }

    private ServicioResponse convertir(Servicio servicio) {
        return new ServicioResponse(
            servicio.getId(),
            servicio.getCodigo(),
            servicio.getCategoria(),
            servicio.getNombre(),
            servicio.getEspecie(),
            servicio.getDuracion(),
            calcularDuracionMinutos(servicio.getDuracion()),
            servicio.getPrecio(),
            servicio.getObs(),
            servicio.getImagen()
        );
    }

    private int calcularDuracionMinutos(String duracion) {
        if (duracion == null || duracion.isBlank()) {
            throw new IllegalStateException("Duracion del servicio no configurada");
        }

        String[] partes = duracion.trim().split("\\s+");

        if (partes.length != 2) {
            throw new IllegalStateException("Formato de duracion no reconocido");
        }

        int cantidad;

        try {
            cantidad = Integer.parseInt(partes[0]);
        } catch (NumberFormatException error) {
            throw new IllegalStateException("Duracion del servicio invalida",error);
        }

        if (cantidad <= 0) {
            throw new IllegalStateException("La duracion debe ser positiva");
        }

        return switch (partes[1]) {
            case "min" -> cantidad;
            case "h" -> Math.multiplyExact(cantidad,60);
            default -> throw new IllegalStateException("Unidad de duracion no reconocida");
        };
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ReservaRemota(String servicio) {
    }
}