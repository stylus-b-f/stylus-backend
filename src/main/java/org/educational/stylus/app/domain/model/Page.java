package org.educational.stylus.app.domain.model;

import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Page {
    private UUID id;
    private UUID documentId;
    private int pageNumber;
    private String textGenerateAI;
    private String userText;
    private Integer rating;
    private Instant createdAt;
}