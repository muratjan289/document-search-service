package com.murat.documentsearchservice.config;


import com.murat.documentsearchservice.messaging.DocumentIndexEvent;
import com.murat.documentsearchservice.service.IndexingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DocumentEventIndexConsumer {


    private final IndexingService indexingService;

    @RabbitListener(queues = RabbitConfig.DOCUMENT_INDEX_QUEUE)
    public void consume(DocumentIndexEvent event) {
        log.info("Received indexing event: eventId={}, documentId={}, eventType={}",
                event.getEventId(),
                event.getDocumentId(),
                event.getEventType());

        indexingService.processDocumentIndexing(event.getDocumentId());
    }




}
