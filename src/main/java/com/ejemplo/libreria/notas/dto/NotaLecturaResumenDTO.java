package com.ejemplo.libreria.notas.dto;

public record NotaLecturaResumenDTO(
        Long libroId,
        long totalNotas,
        double puntuacionMedia
) {}