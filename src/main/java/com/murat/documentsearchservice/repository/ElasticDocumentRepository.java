package com.murat.documentsearchservice.repository;


import com.murat.documentsearchservice.elastic.DocumentIndexModel;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ElasticDocumentRepository extends ElasticsearchRepository<DocumentIndexModel, String> {
}
