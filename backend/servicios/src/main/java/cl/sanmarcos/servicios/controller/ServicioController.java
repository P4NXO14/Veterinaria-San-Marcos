package cl.sanmarcos.servicios.controller;

import cl.sanmarcos.servicios.dto.ServicioRequest;
import cl.sanmarcos.servicios.dto.ServicioResponse;
import cl.sanmarcos.servicios.service.ServicioService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@RestController
@RequestMapping("/api/servicios")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Servicios veterinarios",description = "Gestion del catalogo de servicios veterinarios")
public class ServicioController {
    private final ServicioService service;

    public ServicioController(ServicioService service) {
        this.service = service;
    }

    @Operation(summary = "Crear servicio veterinario")
    @ApiResponse(responseCode = "201",description = "Servicio creado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "409",description = "Conflicto de datos")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<ServicioResponse> crear(
        @Valid @RequestBody ServicioRequest datos,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String autorizacion
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(datos,autorizacion));
    }

    @Operation(summary = "Actualizar servicio veterinario")
    @ApiResponse(responseCode = "200",description = "Servicio actualizado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Servicio no encontrado")
    @ApiResponse(responseCode = "409",description = "Conflicto de datos")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public ResponseEntity<ServicioResponse> actualizar(
        @PathVariable Long id,
        @Valid @RequestBody ServicioRequest datos,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String autorizacion
    ) {
        return ResponseEntity.ok(service.actualizar(id,datos,autorizacion));
    }

    @Operation(summary = "Eliminar servicio veterinario")
    @ApiResponse(responseCode = "204",description = "Servicio eliminado correctamente")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Servicio no encontrado")
    @ApiResponse(responseCode = "409",description = "El servicio tiene registros asociados")
    @ApiResponse(responseCode = "503",description = "Microservicio requerido no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable Long id,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String autorizacion
    ) {
        service.eliminar(id,autorizacion);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Listar todos los servicios")
    @GetMapping
    public ResponseEntity<List<ServicioResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @Operation(summary = "Listar servicios destacados")
    @GetMapping("/destacados")
    public ResponseEntity<List<ServicioResponse>> listarDestacados() {
        return ResponseEntity.ok(service.listarDestacados());
    }

    @Operation(summary = "Modificar servicio destacado")
    @ApiResponse(responseCode = "204",description = "Servicio destacado actualizado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Servicio no encontrado")
    @ApiResponse(responseCode = "409",description = "Limite de servicios destacados alcanzado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/codigo/{codigo}/destacado")
    public ResponseEntity<Void> cambiarDestacado(
        @PathVariable String codigo,
        @RequestBody EstadoDestacadoRequest datos,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String autorizacion
    ) {
        if (datos == null || datos.destacado() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Debes indicar si el servicio es destacado");
        }

        service.cambiarDestacado(codigo,datos.destacado(),autorizacion);
        return ResponseEntity.noContent().build();
    }

    public record EstadoDestacadoRequest(Boolean destacado) {
    }

    @Operation(summary = "Buscar servicio por ID")
    @GetMapping("/{id}")
    public ResponseEntity<ServicioResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Buscar servicio por codigo")
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<ServicioResponse> buscarPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }

    @Operation(summary = "Listar servicios por categoria")
    @GetMapping("/categoria/{categoria}")
    public ResponseEntity<List<ServicioResponse>> listarPorCategoria(@PathVariable String categoria) {
        return ResponseEntity.ok(service.listarPorCategoria(categoria));
    }

    @Operation(summary = "Consultar profesionales compatibles")
    @GetMapping("/codigo/{codigo}/profesionales")
    public ResponseEntity<List<String>> profesionalesCompatibles(@PathVariable String codigo) {
        return ResponseEntity.ok(service.profesionalesCompatibles(codigo));
    }
}