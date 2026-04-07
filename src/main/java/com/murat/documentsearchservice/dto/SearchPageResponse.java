package com.murat.documentsearchservice.dto;


import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;
import java.util.List;

@Getter
@Builder
public class SearchPageResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    private List<DocumentResponse> content;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

}

