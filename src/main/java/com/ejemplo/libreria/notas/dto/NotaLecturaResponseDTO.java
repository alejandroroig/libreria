package com.ejemplo.libreria.notas.dto;

public record NotaLecturaResponseDTO(
        String id,
        Long libroId,
        String autor,
        Integer puntuacion,
        String comentario
) {}