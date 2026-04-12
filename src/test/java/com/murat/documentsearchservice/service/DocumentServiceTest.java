package com.murat.documentsearchservice.service;

import com.murat.documentsearchservice.dto.CreateDocumentRequest;
import com.murat.documentsearchservice.dto.DocumentResponse;
import com.murat.documentsearchservice.dto.UpdateDocumentRequest;
import com.murat.documentsearchservice.entity.DocumentEntity;
import com.murat.documentsearchservice.entity.DocumentStatus;
import com.murat.documentsearchservice.exception.DocumentNotFoundException;
import com.murat.documentsearchservice.messaging.DocumentIndexEventProducer;
import com.murat.documentsearchservice.repository.DocumentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DocumentServiceTest {


    @Mock
    private DocumentRepository documentRepository;

    @Mock
    private DocumentIndexEventProducer documentIndexEventProducer;

    @InjectMocks
    private DocumentService documentService;

    private static final String TITLE = "Creator Agreement";
    private static final String UPDATED_TITLE = "Updated Creator Agreement";
    private static final String CONTENT = "Verification rules";
    private static final String UPDATED_CONTENT = "Updated verification rules";
    private static final String DOCUMENT_TYPE = "contract";
    private static final String UPDATED_DOCUMENT_TYPE = "policy";
    private static final String JURISDICTION = "TR";
    private static final String UPDATED_JURISDICTION = "US";



    @Test
    void createShouldSaveDocumentAndPublishCreatedEvent() {
        UUID documentId = UUID.randomUUID();
        CreateDocumentRequest request = buildCreateRequest();

        DocumentEntity entity = buildDocumentEntity(documentId, DocumentStatus.INDEX_PENDING);

        when(documentRepository.save(any(DocumentEntity.class))).thenReturn(entity);

        DocumentResponse response = documentService.create(request);

        assertNotNull(response);
        assertEquals(documentId, response.getId());
        assertEquals(TITLE, response.getTitle());
        assertEquals(CONTENT, response.getContent());
        assertEquals(DOCUMENT_TYPE, response.getDocumentType());
        assertEquals(JURISDICTION, response.getJurisdiction());
        assertEquals(DocumentStatus.INDEX_PENDING, response.getStatus());

        ArgumentCaptor<DocumentEntity> entityCaptor = ArgumentCaptor.forClass(DocumentEntity.class);
        verify(documentRepository).save(entityCaptor.capture());

        DocumentEntity entityToSave = entityCaptor.getValue();
        assertEquals(TITLE, entityToSave.getTitle());
        assertEquals(CONTENT, entityToSave.getContent());
        assertEquals(DOCUMENT_TYPE, entityToSave.getDocumentType());
        assertEquals(JURISDICTION, entityToSave.getJurisdiction());
        assertEquals(DocumentStatus.INDEX_PENDING, entityToSave.getStatus());

        verify(documentIndexEventProducer).publishDocumentCreated(documentId);
    }

    @Test
    void getById_shouldReturnDocumentResponse_whenDocumentExists() {
        UUID documentId = UUID.randomUUID();
        DocumentEntity entity = buildDocumentEntity(documentId, DocumentStatus.INDEXED);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(entity));

        DocumentResponse response = documentService.getById(documentId);

        assertNotNull(response);
        assertEquals(documentId, response.getId());
        assertEquals(TITLE, response.getTitle());
        assertEquals(CONTENT, response.getContent());
        assertEquals(DOCUMENT_TYPE, response.getDocumentType());
        assertEquals(JURISDICTION, response.getJurisdiction());
        assertEquals(DocumentStatus.INDEXED, response.getStatus());

        verify(documentRepository).findById(documentId);
        verifyNoInteractions(documentIndexEventProducer);
    }

    @Test
    void getById_shouldThrowException_whenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();

        when(documentRepository.findById(documentId)).thenReturn(Optional.empty());

        assertThrows(DocumentNotFoundException.class, () -> documentService.getById(documentId));

        verify(documentRepository).findById(documentId);
        verifyNoInteractions(documentIndexEventProducer);
    }

    @Test
    void update_shouldUpdateDocumentAndPublishUpdatedEvent() {
        UUID documentId = UUID.randomUUID();
        UpdateDocumentRequest request = buildUpdateRequest();

        DocumentEntity existingEntity = buildDocumentEntity(documentId, DocumentStatus.INDEXED);
        DocumentEntity updatedEntity = buildUpdatedDocumentEntity(documentId, DocumentStatus.INDEX_PENDING, existingEntity.getCreatedAt());

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(existingEntity));
        when(documentRepository.save(any(DocumentEntity.class))).thenReturn(updatedEntity);

        DocumentResponse response = documentService.updateDocument(documentId, request);

        assertNotNull(response);
        assertEquals(documentId, response.getId());
        assertEquals(UPDATED_TITLE, response.getTitle());
        assertEquals(UPDATED_CONTENT, response.getContent());
        assertEquals(UPDATED_DOCUMENT_TYPE, response.getDocumentType());
        assertEquals(UPDATED_JURISDICTION, response.getJurisdiction());
        assertEquals(DocumentStatus.INDEX_PENDING, response.getStatus());

        verify(documentRepository).findById(documentId);
        verify(documentRepository).save(existingEntity);
        verify(documentIndexEventProducer).publishDocumentUpdated(documentId);

        assertEquals(UPDATED_TITLE, existingEntity.getTitle());
        assertEquals(UPDATED_CONTENT, existingEntity.getContent());
        assertEquals(UPDATED_DOCUMENT_TYPE, existingEntity.getDocumentType());
        assertEquals(UPDATED_JURISDICTION, existingEntity.getJurisdiction());
        assertEquals(DocumentStatus.INDEX_PENDING, existingEntity.getStatus());
    }

    @Test
    void update_shouldThrowException_whenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();
        UpdateDocumentRequest request = buildUpdateRequest();

        when(documentRepository.findById(documentId)).thenReturn(Optional.empty());

        assertThrows(DocumentNotFoundException.class, () -> documentService.updateDocument(documentId, request));

        verify(documentRepository).findById(documentId);
        verify(documentRepository, never()).save(any(DocumentEntity.class));
        verifyNoInteractions(documentIndexEventProducer);
    }

    @Test
    void reindexDocument_shouldMarkPendingAndPublishReindexEvent() {
        UUID documentId = UUID.randomUUID();
        DocumentEntity entity = buildDocumentEntity(documentId, DocumentStatus.INDEXED);

        when(documentRepository.findById(documentId)).thenReturn(Optional.of(entity));
        when(documentRepository.save(any(DocumentEntity.class))).thenReturn(entity);

        documentService.reindexDocument(documentId);

        verify(documentRepository).findById(documentId);
        verify(documentRepository).save(entity);
        verify(documentIndexEventProducer).publishDocumentReindexRequested(documentId);

        assertEquals(DocumentStatus.INDEX_PENDING, entity.getStatus());
    }

    @Test
    void reindexDocument_shouldThrowException_whenDocumentNotFound() {
        UUID documentId = UUID.randomUUID();

        when(documentRepository.findById(documentId)).thenReturn(Optional.empty());

        assertThrows(DocumentNotFoundException.class, () -> documentService.reindexDocument(documentId));

        verify(documentRepository).findById(documentId);
        verify(documentRepository, never()).save(any(DocumentEntity.class));
        verifyNoInteractions(documentIndexEventProducer);
    }

    @Test
    void reindexAllDocuments_shouldMarkDocumentsPendingAndPublishEvents() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();

        DocumentEntity first = buildDocumentEntity(firstId, DocumentStatus.INDEXED);
        DocumentEntity second = buildSecondDocumentEntity(secondId, DocumentStatus.INDEXED);

        Page<DocumentEntity> page = new PageImpl<>(List.of(first, second), PageRequest.of(0, 100), 2);

        when(documentRepository.findAll(PageRequest.of(0, 100))).thenReturn(page);
        when(documentRepository.saveAll(anyList())).thenReturn(List.of(first, second));

        documentService.reindexAllDocuments();

        verify(documentRepository).findAll(PageRequest.of(0, 100));
        verify(documentRepository).saveAll(List.of(first, second));
        verify(documentIndexEventProducer).publishDocumentReindexRequested(firstId);
        verify(documentIndexEventProducer).publishDocumentReindexRequested(secondId);

        assertEquals(DocumentStatus.INDEX_PENDING, first.getStatus());
        assertEquals(DocumentStatus.INDEX_PENDING, second.getStatus());
    }

    private CreateDocumentRequest buildCreateRequest() {
        CreateDocumentRequest request = new CreateDocumentRequest();
        request.setTitle(TITLE);
        request.setContent(CONTENT);
        request.setDocumentType(DOCUMENT_TYPE);
        request.setJurisdiction(JURISDICTION);
        return request;
    }

    private UpdateDocumentRequest buildUpdateRequest() {
        UpdateDocumentRequest request = new UpdateDocumentRequest();
        request.setTitle(UPDATED_TITLE);
        request.setContent(UPDATED_CONTENT);
        request.setDocumentType(UPDATED_DOCUMENT_TYPE);
        request.setJurisdiction(UPDATED_JURISDICTION);
        return request;
    }

    private DocumentEntity buildDocumentEntity(UUID id, DocumentStatus status) {
        Instant now = Instant.now();
        return DocumentEntity.builder()
                .id(id)
                .title(TITLE)
                .content(CONTENT)
                .documentType(DOCUMENT_TYPE)
                .jurisdiction(JURISDICTION)
                .status(status)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    private DocumentEntity buildUpdatedDocumentEntity(UUID id, DocumentStatus status, Instant createdAt) {
        return DocumentEntity.builder()
                .id(id)
                .title(UPDATED_TITLE)
                .content(UPDATED_CONTENT)
                .documentType(UPDATED_DOCUMENT_TYPE)
                .jurisdiction(UPDATED_JURISDICTION)
                .status(status)
                .createdAt(createdAt)
                .updatedAt(Instant.now())
                .build();
    }

    private DocumentEntity buildSecondDocumentEntity(UUID id, DocumentStatus status) {
        Instant now = Instant.now();
        return DocumentEntity.builder()
                .id(id)
                .title("Policy Document")
                .content("Moderation policy")
                .documentType("policy")
                .jurisdiction("US")
                .status(status)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
}









