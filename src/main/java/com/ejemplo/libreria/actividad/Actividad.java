package com.ejemplo.libreria.actividad;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "actividad")
@Getter
@NoArgsConstructor
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String tipo;
    private String entidad;
    private String entidadId;
    private Instant fecha;

    public Actividad(String tipo, String entidad, String entidadId) {
        this.tipo = tipo;
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.fecha = Instant.now();
    }
}