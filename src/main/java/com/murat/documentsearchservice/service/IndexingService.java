package com.murat.documentsearchservice.service;

import com.murat.documentsearchservice.elastic.DocumentIndexModel;
import com.murat.documentsearchservice.entity.DocumentEntity;
import com.murat.documentsearchservice.entity.DocumentStatus;
import com.murat.documentsearchservice.exception.DocumentNotFoundException;
import com.murat.documentsearchservice.repository.DocumentRepository;
import com.murat.documentsearchservice.repository.ElasticDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.print.Doc;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class IndexingService {


    private final DocumentRepository documentRepository;
    private final ElasticDocumentRepository elasticDocumentRepository;

    @Transactional
    public void processDocumentIndexing(UUID documentId) {
        DocumentEntity entity = documentRepository.findById(documentId)
                .orElseThrow(() -> new DocumentNotFoundException(documentId));

        entity.setStatus(DocumentStatus.INDEXING);
        documentRepository.save(entity);

        try {
            DocumentIndexModel indexModel = mapToIndexModel(entity);
            elasticDocumentRepository.save(indexModel);

            entity.setStatus(DocumentStatus.INDEXED);
            documentRepository.save(entity);
        } catch (Exception ex) {
            entity.setStatus(DocumentStatus.INDEX_FAILED);
            documentRepository.save(entity);
            throw ex;

        }
    }

    private DocumentIndexModel mapToIndexModel (DocumentEntity entity) {
        return DocumentIndexModel.builder()
                .id(entity.getId().toString())
                .title(entity.getTitle())
                .content(entity.getContent())
                .documentType(entity.getDocumentType())
                .jurisdiction(entity.getJurisdiction())
                .status(DocumentStatus.INDEXED)
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }


}
