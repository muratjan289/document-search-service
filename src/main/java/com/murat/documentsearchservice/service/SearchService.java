package com.murat.documentsearchservice.service;

import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import com.murat.documentsearchservice.config.CacheConfig;
import com.murat.documentsearchservice.dto.DocumentResponse;
import com.murat.documentsearchservice.dto.SearchPageResponse;
import com.murat.documentsearchservice.elastic.DocumentIndexModel;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders.*;

@Service
@RequiredArgsConstructor
public class SearchService {

    private final ElasticsearchOperations elasticsearchOperations;


//    @org.springframework.cache.annotation.Cacheable(
//            value = CacheConfig.SEARCH_CACHE,
//            key = "T(String).valueOf(#query) + '|' + T(String).valueOf(#documentType) + '|' + T(String).valueOf(#jurisdiction) + '|' + #page + '|' + #size"
//    )
    @Cacheable(value = CacheConfig.SEARCH_CACHE)
    public SearchPageResponse search(String query, String documentType, String jurisdiction, int page, int size){
        List<Query>  mustQueries = new ArrayList<>();
        List<Query> filterQueries = new ArrayList<>();

        if (query != null && !query.isBlank()) {
            mustQueries.add(
                    multiMatch(m-> m
                            .query(query)
                            .fields("title", "content")
                    )
            );
        }

        if (documentType != null && !documentType.isBlank()) {
            filterQueries.add(
                    term(t -> t
                            .field("documentType")
                            .value(documentType)
                    )
            );
        }

        if (jurisdiction != null && !jurisdiction.isBlank()) {
            filterQueries.add(
                    term(t -> t

                            .field("jurisdiction")
                            .value(jurisdiction)
            )
            );
        }
        NativeQuery searchQuery = NativeQuery.builder()
                .withQuery(
                        bool(b -> b
                                .must(mustQueries)
                                .filter(filterQueries)
                        )
                )
                .withPageable(PageRequest.of(page,size))
                .build();

        SearchHits<DocumentIndexModel> searchHits =
                elasticsearchOperations.search(searchQuery, DocumentIndexModel.class);

        List<DocumentResponse> content = searchHits.getSearchHits().stream()
                .map(SearchHit::getContent)
                .map(this::mapToResponse)
                .toList();

        long totalElements = searchHits.getTotalHits();
        int totalPages = (int) Math.ceil((double) totalElements / size);

        return SearchPageResponse.builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .build();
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
