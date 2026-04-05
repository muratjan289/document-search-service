package com.murat.documentsearchservice.controller;


import com.murat.documentsearchservice.dto.CreateDocumentRequest;
import com.murat.documentsearchservice.dto.DocumentPageResponse;
import com.murat.documentsearchservice.dto.DocumentResponse;
import com.murat.documentsearchservice.dto.UpdateDocumentRequest;
import com.murat.documentsearchservice.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentResponse createDocument(@Valid @RequestBody CreateDocumentRequest request){
        return documentService.create(request);
    }

    @GetMapping("/{id}")
    public DocumentResponse getDocumentById(@PathVariable UUID id){
        return documentService.getById(id);
    }


    @GetMapping
    public DocumentPageResponse getDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return documentService.getDocuments(page, size);
    }

    @PutMapping("/{id}")
    public DocumentResponse updateDocument(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateDocumentRequest request
    ) {
        return documentService.updateDocument(id,request);
    }


}
