package com.ejemplo.libreria.actividad;

import com.ejemplo.libreria.catalogo.api.eventos.LibroEvent;
import com.ejemplo.libreria.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class ActividadLibroEventConsumer {

    private final ActividadService actividadService;
    private final JsonMapper jsonMapper;

    @RabbitListener(queues = RabbitMQConfig.ACTIVIDAD_LIBRO_QUEUE)
    public void recibir(String payload) {
        System.out.println("[RABBIT] recibir() en hilo: " + Thread.currentThread().getName());

        LibroEvent event = jsonMapper.readValue(payload, LibroEvent.class);

        actividadService.registrar(event.tipo(), "Libro", event.libroId().toString());
    }
}