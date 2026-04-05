package com.murat.documentsearchservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDocumentRequest {


    @NotBlank
    private String title;

    @NotBlank
    private String content;

    @Size(max = 100)
    private String documentType;

    @Size(max = 50)
    private String jurisdiction;



}
