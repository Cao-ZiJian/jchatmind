package com.kama.jchatmind.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateKnowledgeBaseRequest {
    @NotBlank
    @Size(max = 128)
    private String name;
    private String description;
}

