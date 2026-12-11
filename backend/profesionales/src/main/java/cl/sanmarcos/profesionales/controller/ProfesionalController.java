package cl.sanmarcos.profesionales.controller;

import cl.sanmarcos.profesionales.dto.ProfesionalResponse;
import cl.sanmarcos.profesionales.service.ProfesionalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/profesionales")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Profesionales veterinarios",description = "Consulta de profesionales, especialidades y turnos")
public class ProfesionalController {
    private final ProfesionalService service;

    public ProfesionalController(ProfesionalService service) {
        this.service = service;
    }

    @Operation(summary = "Listar todos los profesionales")
    @ApiResponse(responseCode = "200",description = "Profesionales obtenidos correctamente")
    @GetMapping
    public ResponseEntity<List<ProfesionalResponse>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @Operation(summary = "Buscar profesional por ID")
    @ApiResponse(responseCode = "200",description = "Profesional encontrado")
    @ApiResponse(responseCode = "404",description = "Profesional no encontrado")
    @GetMapping("/{id}")
    public ResponseEntity<ProfesionalResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Buscar profesional por codigo")
    @ApiResponse(responseCode = "200",description = "Profesional encontrado")
    @ApiResponse(responseCode = "400",description = "Codigo invalido")
    @ApiResponse(responseCode = "404",description = "Profesional no encontrado")
    @GetMapping("/codigo/{codigo}")
    public ResponseEntity<ProfesionalResponse> buscarPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(service.buscarPorCodigo(codigo));
    }
}