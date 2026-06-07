package com.kama.jchatmind.model.request;

import com.kama.jchatmind.model.dto.AgentDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class CreateAgentRequest {
    @NotBlank
    @Size(max = 128)
    private String name;
    private String description;
    @NotBlank
    @Size(max = 8000)
    private String systemPrompt;
    @NotBlank
    @Size(max = 64)
    private String model;
    @NotNull
    private List<String> allowedTools;
    @NotNull
    private List<String> allowedKbs;
    @NotNull
    private AgentDTO.ChatOptions chatOptions;
}
