package com.ejemplo.libreria.notas;

import com.ejemplo.libreria.notas.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/libros/{libroId}/notas")
@RequiredArgsConstructor
public class LibroNotaLecturaController {

    private final NotaLecturaService notaLecturaService;

    @GetMapping
    public List<NotaLecturaResponseDTO> findByLibroId(@PathVariable Long libroId) {
        return notaLecturaService.findByLibroId(libroId);
    }

    @GetMapping("/resumen")
    public NotaLecturaResumenDTO resumen(@PathVariable Long libroId) {
        return notaLecturaService.getResumenByLibroId(libroId);
    }

    @PostMapping
    public ResponseEntity<NotaLecturaResponseDTO> create(
            @PathVariable Long libroId,
            @Valid @RequestBody NotaLecturaRequestDTO dto,
            Principal principal
    ) {
        NotaLecturaCreateDTO createDTO = new NotaLecturaCreateDTO(
                libroId,
                principal.getName(),
                dto.puntuacion(),
                dto.comentario()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(notaLecturaService.create(createDTO));
    }
}
