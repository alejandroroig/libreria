package com.ejemplo.libreria.catalogo.api.eventos;

public record LibroEvent(String tipo, Long libroId) {

    public static final String CREADO = "CREADO";
    public static final String ACTUALIZADO = "ACTUALIZADO";
    public static final String ELIMINADO = "ELIMINADO";
}