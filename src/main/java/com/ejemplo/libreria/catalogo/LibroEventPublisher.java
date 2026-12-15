package com.ejemplo.libreria.catalogo;

import com.ejemplo.libreria.catalogo.api.eventos.LibroEvent;
import com.ejemplo.libreria.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
@RequiredArgsConstructor
public class LibroEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public void publicar(String tipo, Long libroId) {
        String accion = switch (tipo) {
            case LibroEvent.CREADO -> "creado";
            case LibroEvent.ACTUALIZADO -> "actualizado";
            case LibroEvent.ELIMINADO -> "eliminado";
            default -> throw new IllegalArgumentException("Tipo de evento desconocido: " + tipo);
        };

        String payload = jsonMapper.writeValueAsString(new LibroEvent(tipo, libroId));
        rabbitTemplate.convertAndSend(RabbitMQConfig.CATALOGO_EXCHANGE, "libro." + accion, payload);
    }
}