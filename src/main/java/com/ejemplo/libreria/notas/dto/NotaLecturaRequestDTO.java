package com.ejemplo.libreria.notas.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NotaLecturaRequestDTO(
        @NotNull @Min(1) @Max(10) Integer puntuacion,
        @NotBlank String comentario
) {}