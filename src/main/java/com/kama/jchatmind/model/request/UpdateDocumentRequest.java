package com.kama.jchatmind.model.request;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateDocumentRequest {
    private String filename;
    private String filetype;
    @Min(0)
    private Long size;
}

