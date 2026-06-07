package com.kama.jchatmind.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateChatSessionRequest {
    @NotBlank
    private String agentId;
    @NotBlank
    @Size(max = 255)
    private String title;
}
