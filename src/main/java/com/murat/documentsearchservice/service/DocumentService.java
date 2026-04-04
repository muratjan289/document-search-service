package com.murat.documentsearchservice.service;


import com.murat.documentsearchservice.dto.CreateDocumentRequest;
import com.murat.documentsearchservice.dto.DocumentResponse;
import com.murat.documentsearchservice.entity.DocumentEntity;
import com.murat.documentsearchservice.entity.DocumentStatus;
import com.murat.documentsearchservice.exception.DocumentNotFoundException;
import com.murat.documentsearchservice.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;

    public DocumentResponse create(CreateDocumentRequest request) {
        Instant now = Instant.now();

        DocumentEntity entity = DocumentEntity.builder()
                .id(UUID.randomUUID())
                .title(request.getTitle())
                .content(request.getContent())
                .documentType(request.getDocumentType())
                .jurisdiction(request.getJurisdiction())
                .status(DocumentStatus.INDEX_PENDING)
                .createdAt(now)
                .updatedAt(now)
                .build();

        DocumentEntity saved = documentRepository.save(entity);

        return mapToResponse(saved);
    }

    public DocumentResponse getById(UUID documentId) {
        DocumentEntity entity = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        return mapToResponse(entity);
    }

    private DocumentResponse mapToResponse (DocumentEntity entity) {
        return DocumentResponse.builder()
                .id(entity.getId())
                .title(entity.getTitle())
                .content(entity.getContent())
                .documentType(entity.getDocumentType())
                .jurisdiction(entity.getJurisdiction())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();


    }


}
