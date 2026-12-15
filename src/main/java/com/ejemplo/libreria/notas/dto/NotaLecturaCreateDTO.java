package com.ejemplo.libreria.notas.dto;

public record NotaLecturaCreateDTO(
        Long libroId,
        String autor,
        Integer puntuacion,
        String comentario
) {}