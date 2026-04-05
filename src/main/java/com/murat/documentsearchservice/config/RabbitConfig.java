package com.murat.documentsearchservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.DirectExchange;

@Configuration
public class RabbitConfig {

    public static final String DOCUMENT_INDEX_EXCHANGE = "document.index.exchange";
    public static final String DOCUMENT_INDEX_QUEUE = "document.index.queue";
    public static final String DOCUMENT_INDEX_ROUTING_KEY = "document.index.routing.key";

    @Bean
    public DirectExchange documentIndexExchange() {
        return new DirectExchange(DOCUMENT_INDEX_EXCHANGE);
    }

    @Bean
    public Queue documentIndexQueue() {
        return new Queue(DOCUMENT_INDEX_QUEUE);
    }

    @Bean
    public Binding documentIndexBinding(Queue documentIndexQueue, DirectExchange documentIndexExchange) {
        return BindingBuilder.bind(documentIndexQueue)
                .to(documentIndexExchange)
                .with(DOCUMENT_INDEX_ROUTING_KEY);
    }

    @Bean
    public JacksonJsonMessageConverter jacksonJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(
            ConnectionFactory connectionFactory,
            JacksonJsonMessageConverter jacksonJsonMessageConverter
    ){
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jacksonJsonMessageConverter);
        return rabbitTemplate;
    }


}
