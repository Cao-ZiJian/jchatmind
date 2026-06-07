package com.kama.jchatmind.model.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateDocumentRequest {
    @NotBlank
    private String kbId;
    @NotBlank
    private String filename;
    @NotBlank
    private String filetype;
    @NotNull
    @Min(1)
    private Long size;
}

