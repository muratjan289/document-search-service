package com.murat.documentsearchservice.service;

import com.murat.documentsearchservice.dto.DocumentResponse;
import com.murat.documentsearchservice.elastic.DocumentIndexModel;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

import static co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders.multiMatch;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final ElasticsearchOperations elasticsearchOperations;


    public List<DocumentResponse> search(String query){

        // Perform full-text search across title and content fields
        NativeQuery searchQuery = NativeQuery.builder()
                .withQuery(multiMatch(m->m
                        .query(query)
                        .fields("title", "content")
                ))
                .build();

        return elasticsearchOperations.search(searchQuery, DocumentIndexModel.class)
                .stream()
                .map(SearchHit::getContent)
                .map(this::mapToResponse)
                .toList();

    }



    private DocumentResponse mapToResponse(DocumentIndexModel model){
        return DocumentResponse.builder()
                .id(UUID.fromString(model.getId()))
                .title(model.getTitle())
                .content(model.getContent())
                .documentType(model.getDocumentType())
                .jurisdiction(model.getJurisdiction())
                .status(model.getStatus())
                .createdAt(model.getCreatedAt())
                .updatedAt(model.getUpdatedAt())
                .build();
    }


}
