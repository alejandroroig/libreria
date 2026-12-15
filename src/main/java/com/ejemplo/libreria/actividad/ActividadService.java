package com.ejemplo.libreria.actividad;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActividadService {

    private final ActividadRepository actividadRepository;

    @Transactional
    public void registrar(String tipo, String entidad, String entidadId) {
        actividadRepository.save(new Actividad(tipo, entidad, entidadId));
    }

    @Transactional(readOnly = true)
    public List<Actividad> listar() {
        return actividadRepository.findAllByOrderByFechaDesc();
    }
}