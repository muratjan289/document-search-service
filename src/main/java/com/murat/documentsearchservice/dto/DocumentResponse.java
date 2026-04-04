package com.murat.documentsearchservice.dto;


import com.murat.documentsearchservice.entity.DocumentStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class DocumentResponse {


    private UUID id;
    private String title;
    private String content;
    private String documentType;
    private String jurisdiction;
    private DocumentStatus status;
    private Instant createdAt;
    private Instant updatedAt;


}
