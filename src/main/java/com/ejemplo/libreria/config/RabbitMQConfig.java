package com.ejemplo.libreria.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String CATALOGO_EXCHANGE = "catalogo.exchange";
    public static final String ACTIVIDAD_LIBRO_QUEUE = "actividad.libro.queue";

    @Bean
    public TopicExchange catalogoExchange() {
        return new TopicExchange(CATALOGO_EXCHANGE);
    }

    @Bean
    public Queue actividadLibroQueue() {
        return new Queue(ACTIVIDAD_LIBRO_QUEUE);
    }

    @Bean
    public Binding actividadLibroBinding(Queue actividadLibroQueue, TopicExchange catalogoExchange) {
        return BindingBuilder.bind(actividadLibroQueue)
                .to(catalogoExchange)
                .with("libro.*");
    }
}