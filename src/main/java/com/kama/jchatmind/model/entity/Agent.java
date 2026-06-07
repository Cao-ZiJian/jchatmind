package com.kama.jchatmind.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Agent {
    private String id;
    private String name;
    private String description;
    private String systemPrompt;
    private String model;
    private String allowedTools;
    private String allowedKbs;
    private String chatOptions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
