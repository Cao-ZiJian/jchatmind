package com.kama.jchatmind.model.request;

import com.kama.jchatmind.model.dto.ChatMessageDTO;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateChatMessageRequest {
    @NotBlank
    private String agentId;
    @NotBlank
    private String sessionId;
    @NotNull
    private ChatMessageDTO.RoleType role;
    @NotBlank
    @Size(max = 20000)
    private String content;
    private ChatMessageDTO.MetaData metadata;
}
