package com.ejemplo.libreria.notas;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface NotaLecturaRepository  extends MongoRepository<NotaLectura, String> {
    List<NotaLectura> findByLibroId(Long libroId);
}