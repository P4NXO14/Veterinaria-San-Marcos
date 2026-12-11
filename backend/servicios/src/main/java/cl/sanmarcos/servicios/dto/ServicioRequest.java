package cl.sanmarcos.servicios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ServicioRequest(
    @NotBlank
    @Size(max = 20)
    String codigo,

    @NotBlank
    @Size(max = 50)
    String categoria,

    @NotBlank
    @Size(max = 150)
    String nombre,

    @NotBlank
    @Size(max = 80)
    String especie,

    @NotBlank
    @Size(max = 20)
    String duracion,

    @NotNull
    @PositiveOrZero
    Integer precio,

    @NotBlank
    @Size(max = 255)
    String obs,

    @NotBlank
    @Size(max = 255)
    String imagen
) {
}