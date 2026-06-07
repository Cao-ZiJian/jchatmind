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
public class ChunkBgeM3 {
    private String id;
    private String kbId;
    private String docId;
    private String content;
    private String metadata;
    private float[] embedding;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
