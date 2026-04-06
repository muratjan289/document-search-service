package com.murat.documentsearchservice.messaging;


import com.murat.documentsearchservice.config.RabbitConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;


@Component
@RequiredArgsConstructor
public class DocumentIndexEventProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publishDocumentCreated(UUID documentId){
        publish(documentId, "DOCUMENT_CREATED");
    }

    public void publishDocumentUpdated(UUID documentId){
        publish(documentId, "DOCUMENT_UPDATED");
    }

    public void publishDocumentReindexRequested(UUID documentId){
        publish(documentId," DOCUMENT_REINDEX_REQUESTED");
    }


    private void publish(UUID documentId, String eventType){
        DocumentIndexEvent event = DocumentIndexEvent.builder()
                .eventId(UUID.randomUUID())
                .documentId(documentId)
                .eventType(eventType)
                .occurredAt(Instant.now())
                .build();

        rabbitTemplate.convertAndSend(
                RabbitConfig.DOCUMENT_INDEX_EXCHANGE,
                RabbitConfig.DOCUMENT_INDEX_ROUTING_KEY,
                event
        );
    }




}
