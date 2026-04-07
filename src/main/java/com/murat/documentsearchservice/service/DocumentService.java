package com.murat.documentsearchservice.service;


import com.murat.documentsearchservice.config.CacheConfig;
import com.murat.documentsearchservice.messaging.DocumentIndexEventProducer;
import com.murat.documentsearchservice.dto.CreateDocumentRequest;
import com.murat.documentsearchservice.dto.DocumentPageResponse;
import com.murat.documentsearchservice.dto.DocumentResponse;
import com.murat.documentsearchservice.dto.UpdateDocumentRequest;
import com.murat.documentsearchservice.entity.DocumentEntity;
import com.murat.documentsearchservice.entity.DocumentStatus;
import com.murat.documentsearchservice.exception.DocumentNotFoundException;
import com.murat.documentsearchservice.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentIndexEventProducer documentIndexEventProducer;

    @CacheEvict(value = CacheConfig.SEARCH_CACHE, allEntries = true)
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
        documentIndexEventProducer.publishDocumentCreated(saved.getId());
        return mapToResponse(saved);
    }

    public DocumentPageResponse getDocuments(int page , int size) {
        PageRequest pageRequest = PageRequest.of(page, size);
        Page<DocumentEntity> documentPage = documentRepository.findAll(pageRequest);

        List<DocumentResponse> content = documentPage.getContent().stream()
                .map(this::mapToResponse)
                .toList();

        return DocumentPageResponse.builder()
                .content(content)
                .page(documentPage.getNumber())
                .size(documentPage.getSize())
                .totalElements(documentPage.getTotalElements())
                .totalPages(documentPage.getTotalPages())
                .build();
    }

    @CacheEvict(value = CacheConfig.SEARCH_CACHE, allEntries = true)
    public DocumentResponse updateDocument(UUID documentId, UpdateDocumentRequest request) {
        DocumentEntity documentEntity = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        documentEntity.setTitle(request.getTitle());
        documentEntity.setContent(request.getContent());
        documentEntity.setDocumentType(request.getDocumentType());
        documentEntity.setJurisdiction(request.getJurisdiction());
        documentEntity.setStatus(DocumentStatus.INDEX_PENDING);
        documentEntity.setUpdatedAt(Instant.now());

        DocumentEntity updated = documentRepository.save(documentEntity);
        documentIndexEventProducer.publishDocumentUpdated(updated.getId());

        return mapToResponse(updated);

    }

    public DocumentResponse getById(UUID documentId) {
        DocumentEntity entity = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        return mapToResponse(entity);
    }

    //reindex in elasticsearch the document with id
    @CacheEvict(value = CacheConfig.SEARCH_CACHE, allEntries = true)
    public DocumentResponse reindexDocument(UUID documentId) {
        DocumentEntity entity = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        entity.setStatus(DocumentStatus.INDEX_PENDING);
        entity.setUpdatedAt(Instant.now());

        DocumentEntity updated = documentRepository.save(entity);
        documentIndexEventProducer.publishDocumentReindexRequested(updated.getId());

        return mapToResponse(updated);
    }

    @CacheEvict(value = CacheConfig.SEARCH_CACHE, allEntries = true)
    public void reindexAllDocuments(){
        int page = 0;
        int size = 100;

        Page<DocumentEntity> documentPage;
        do{
            documentPage = documentRepository.findAll(PageRequest.of(page, size));
            Instant now = Instant.now();

            for(DocumentEntity entity : documentPage.getContent()) {
                entity.setStatus((DocumentStatus.INDEX_PENDING));
                entity.setUpdatedAt(now);
            }
            documentRepository.saveAll(documentPage.getContent());

            for (DocumentEntity entity : documentPage.getContent()) {
                documentIndexEventProducer.publishDocumentReindexRequested(entity.getId());
            }

            page ++;
        } while(documentPage.hasNext());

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
