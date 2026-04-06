package com.murat.documentsearchservice.controller;

import com.murat.documentsearchservice.dto.DocumentResponse;
import com.murat.documentsearchservice.dto.SearchPageResponse;
import com.murat.documentsearchservice.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {

    private final SearchService searchService;

    @GetMapping
    public SearchPageResponse search(
            @RequestParam(required = false ) String q,
            @RequestParam(required = false) String documentType,
            @RequestParam(required = false) String jurisdiction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    )
    {
        return searchService.search(q, documentType, jurisdiction, page, size);
    }


}
