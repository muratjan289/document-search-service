package com.murat.documentsearchservice.repository;

import com.murat.documentsearchservice.entity.DocumentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DocumentRepository extends JpaRepository<DocumentEntity, UUID> {






}
