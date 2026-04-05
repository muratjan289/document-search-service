package com.murat.documentsearchservice.dto;


import lombok.Builder;
import lombok.Getter;

import java.util.List;

@Getter
@Builder
public class DocumentPageResponse {


    private List<DocumentResponse> content;
    public int page;
    private int size;
    private long totalElements;
    private int totalPages;






}
