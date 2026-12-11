package cl.sanmarcos.reservas.controller;

import cl.sanmarcos.reservas.model.Cita;
import cl.sanmarcos.reservas.service.AutorizacionReservas;
import cl.sanmarcos.reservas.service.CitaService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.PersistenceException;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/citas")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Reservas veterinarias",description = "Gestion de citas y disponibilidad de horarios")
public class CitaController {
    private final CitaService service;
    private final AutorizacionReservas autorizacion;

    public CitaController(CitaService service,AutorizacionReservas autorizacion) {
        this.service = service;
        this.autorizacion = autorizacion;
    }

    @Operation(summary = "Consultar horarios ocupados")
    @ApiResponse(responseCode = "200",description = "Ocupaciones obtenidas correctamente")
    @GetMapping("/ocupaciones")
    public List<Ocupacion> listarOcupaciones() {
        return service.listar().stream()
            .filter(cita -> !"Cancelada".equals(cita.getEstado()))
            .map(cita -> new Ocupacion(
                cita.getServicio(),
                cita.getProfesional(),
                cita.getFecha(),
                cita.getHora(),
                cita.getEstado(),
                cita.getFechaPropuesta(),
                cita.getHoraPropuesta()
            ))
            .toList();
    }

    @Operation(summary = "Listar citas veterinarias")
    @ApiResponse(responseCode = "200",description = "Citas obtenidas correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public List<Cita> listar(
        @Parameter(description = "Correo del cliente propietario de las citas")
        @RequestParam(required = false) String propietario,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        if (propietario != null && !propietario.isBlank()) {
            AutorizacionReservas.Identidad cliente = autorizacion.exigirCliente(credenciales);

            if (!cliente.correo().equalsIgnoreCase(propietario.trim())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,"No puedes consultar citas de otro cliente");
            }

            return service.listarPorPropietario(cliente.correo());
        }

        autorizacion.exigirPersonal(credenciales);
        return service.listar();
    }

    @Operation(summary = "Buscar cita por ID")
    @ApiResponse(responseCode = "200",description = "Cita encontrada correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Cita no encontrada")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public Cita buscar(
        @PathVariable Long id,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        AutorizacionReservas.Identidad usuario = autorizacion.exigirUsuario(credenciales);
        Cita cita = service.buscar(id);

        if (!usuario.rol().equals("admin") && !usuario.rol().equals("recepcionista")
            && (!usuario.rol().equals("cliente") || !usuario.correo().equalsIgnoreCase(cita.getPropietario()))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"No tienes permisos para consultar esta cita");
        }

        return cita;
    }

    @Operation(summary = "Crear una reserva veterinaria",description = "Operacion exclusiva para clientes registrados")
    @ApiResponse(responseCode = "201",description = "Reserva creada correctamente")
    @ApiResponse(responseCode = "400",description = "Datos u horario invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "409",description = "Horario ocupado o conflicto de concurrencia")
    @ApiResponse(responseCode = "503",description = "Microservicio requerido no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<Cita> guardar(
        @Valid @RequestBody Cita cita,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        AutorizacionReservas.Identidad cliente = autorizacion.exigirCliente(credenciales);
        cita.setPropietario(cliente.correo());
        cita.setPropietarioNombre(cliente.nombreCompleto());

        Cita guardada = service.guardar(cita);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @Operation(summary = "Actualizar una reserva veterinaria",description = "Permite gestionar los datos y el estado de una cita")
    @ApiResponse(responseCode = "200",description = "Reserva actualizada correctamente")
    @ApiResponse(responseCode = "400",description = "Datos u horario invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Cita no encontrada")
    @ApiResponse(responseCode = "409",description = "Conflicto de horario o estado")
    @ApiResponse(responseCode = "503",description = "Microservicio requerido no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Cita actualizar(
        @PathVariable Long id,
        @Valid @RequestBody Cita cita,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        autorizacion.exigirPersonal(credenciales);
        return service.actualizar(id,cita);
    }

    @Operation(summary = "Eliminar una reserva veterinaria")
    @ApiResponse(responseCode = "204",description = "Reserva eliminada correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Cita no encontrada")
    @ApiResponse(responseCode = "409",description = "No se puede eliminar una cita atendida")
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

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<Map<String,String>> manejarConflictoDeBloqueo(PessimisticLockingFailureException error) {
        return respuestaConflicto();
    }

    @ExceptionHandler({DataAccessException.class,TransactionException.class,PersistenceException.class})
    public ResponseEntity<Map<String,String>> manejarErrorPersistencia(RuntimeException error) {
        if (esConflictoDeConcurrencia(error)) {
            return respuestaConflicto();
        }

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
            Map.of("error","Error interno","mensaje","No se pudo completar la operacion")
        );
    }

    private ResponseEntity<Map<String,String>> respuestaConflicto() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            Map.of("error","Conflicto de concurrencia","mensaje","No se pudo completar la operacion debido a otra solicitud simultanea")
        );
    }

    private boolean esConflictoDeConcurrencia(Throwable error) {
        Throwable causa = error;

        while (causa != null) {
            if (causa instanceof PessimisticLockingFailureException) {
                return true;
            }

            if (causa instanceof SQLException sql) {
                SQLException actual = sql;

                while (actual != null) {
                    if (actual.getErrorCode() == 1213
                        || actual.getErrorCode() == 1205
                        || "40001".equals(actual.getSQLState())) {
                        return true;
                    }

                    actual = actual.getNextException();
                }
            }

            causa = causa.getCause();
        }

        return false;
    }

    public record Ocupacion(
        String servicio,
        String profesional,
        String fecha,
        String hora,
        String estado,
        String fechaPropuesta,
        String horaPropuesta
    ) {
    }
}