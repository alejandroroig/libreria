package com.ejemplo.libreria.notas;

import com.ejemplo.libreria.catalogo.LibroRepository;
import com.ejemplo.libreria.notas.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotaLecturaService {

    private final NotaLecturaRepository notaLecturaRepository;
    private final LibroRepository libroRepository;

    public List<NotaLecturaResponseDTO> findByLibroId(Long libroId) {
        // 1. Verificamos que el libro exista en el catálogo
        comprobarLibro(libroId);

        // 2. Buscamos en la colección de notas de lectura las notas asociadas al libro
        return notaLecturaRepository.findByLibroId(libroId).stream()
                .map(this::mapToDTO)
                .toList();
    }

    public NotaLecturaResponseDTO create(NotaLecturaCreateDTO dto) {
        comprobarLibro(dto.libroId());

        NotaLectura nota = new NotaLectura();
        nota.setLibroId(dto.libroId());
        nota.setAutor(dto.autor());
        nota.setPuntuacion(dto.puntuacion());
        nota.setComentario(dto.comentario());

        return mapToDTO(notaLecturaRepository.save(nota));
    }

    public NotaLecturaResumenDTO getResumenByLibroId(Long libroId) {
        comprobarLibro(libroId);

        List<NotaLectura> notas =
                notaLecturaRepository.findByLibroId(libroId);

        double media = notas.stream()
                .mapToInt(NotaLectura::getPuntuacion)
                .average()
                .orElse(0.0);

        return new NotaLecturaResumenDTO(libroId, notas.size(), media);
    }

    private void comprobarLibro(Long libroId) {
        if (!libroRepository.existsById(libroId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Libro no encontrado en el catálogo");
        }
    }

    private NotaLecturaResponseDTO mapToDTO(NotaLectura nota) {
        return new NotaLecturaResponseDTO(
                nota.getId(),
                nota.getLibroId(),
                nota.getAutor(),
                nota.getPuntuacion(),
                nota.getComentario()
        );
    }
}