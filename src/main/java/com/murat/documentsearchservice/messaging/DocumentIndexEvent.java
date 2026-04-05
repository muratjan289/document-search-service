package com.murat.documentsearchservice.messaging;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentIndexEvent {

    private UUID eventId;
    private UUID documentId;
    private String eventType;
    private Instant occurredAt;



}
