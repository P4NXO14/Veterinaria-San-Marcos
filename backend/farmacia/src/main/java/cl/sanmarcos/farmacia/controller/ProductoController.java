package cl.sanmarcos.farmacia.controller;

import cl.sanmarcos.farmacia.model.Producto;
import cl.sanmarcos.farmacia.service.AutorizacionFarmacia;
import cl.sanmarcos.farmacia.service.ProductoService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Productos de farmacia",description = "Gestion de productos e inventario de farmacia")
public class ProductoController {
    private final ProductoService service;
    private final AutorizacionFarmacia autorizacion;

    public ProductoController(ProductoService service,AutorizacionFarmacia autorizacion) {
        this.service = service;
        this.autorizacion = autorizacion;
    }

    @Operation(summary = "Listar todos los productos")
    @ApiResponse(responseCode = "200",description = "Productos obtenidos correctamente")
    @GetMapping
    public List<Producto> listar() {
        return service.listar();
    }

    @Operation(summary = "Buscar producto por codigo")
    @ApiResponse(responseCode = "200",description = "Producto encontrado")
    @ApiResponse(responseCode = "400",description = "Codigo invalido")
    @ApiResponse(responseCode = "404",description = "Producto no encontrado")
    @GetMapping("/{id}")
    public Producto buscar(@PathVariable String id) {
        return service.buscar(id);
    }

    @Operation(summary = "Crear producto de farmacia")
    @ApiResponse(responseCode = "201",description = "Producto creado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "409",description = "El codigo del producto ya existe")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<Producto> crear(
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales,
        @RequestBody Producto datos
    ) {
        autorizacion.exigirPersonal(credenciales);
        Producto producto = service.crear(datos);
        return ResponseEntity.status(HttpStatus.CREATED).body(producto);
    }

    @Operation(summary = "Actualizar producto de farmacia")
    @ApiResponse(responseCode = "200",description = "Producto actualizado correctamente")
    @ApiResponse(responseCode = "400",description = "Datos invalidos")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Producto no encontrado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public Producto actualizar(
        @PathVariable String id,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales,
        @RequestBody Producto datos
    ) {
        autorizacion.exigirPersonal(credenciales);
        return service.actualizar(id,datos);
    }

    @Operation(summary = "Eliminar producto de farmacia")
    @ApiResponse(responseCode = "204",description = "Producto eliminado correctamente")
    @ApiResponse(responseCode = "400",description = "Codigo invalido")
    @ApiResponse(responseCode = "401",description = "Credenciales invalidas")
    @ApiResponse(responseCode = "403",description = "Acceso denegado")
    @ApiResponse(responseCode = "404",description = "Producto no encontrado")
    @ApiResponse(responseCode = "503",description = "Microservicio Usuarios no disponible")
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
        @PathVariable String id,
        @Parameter(hidden = true)
        @RequestHeader(value = HttpHeaders.AUTHORIZATION,required = false) String credenciales
    ) {
        autorizacion.exigirPersonal(credenciales);
        service.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}