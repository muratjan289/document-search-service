package com.murat.documentsearchservice.service;

import com.murat.documentsearchservice.entity.DocumentEntity;
import com.murat.documentsearchservice.entity.DocumentStatus;
import com.murat.documentsearchservice.exception.DocumentNotFoundException;
import com.murat.documentsearchservice.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IndexingService {


    private final DocumentRepository documentRepository;

    @Transactional
    public void processDocumentIndexing(UUID documentId) {
        DocumentEntity entity = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        entity.setStatus(DocumentStatus.INDEXING);
        documentRepository.save(entity);

        try {
            // Temporary stub instead of real Elasticsearch indexing
            entity.setStatus(DocumentStatus.INDEXED);
            documentRepository.save(entity);
        } catch (Exception ex) {
            entity.setStatus(DocumentStatus.INDEX_FAILED);
            documentRepository.save(entity);
            throw ex;

        }
    }

}
