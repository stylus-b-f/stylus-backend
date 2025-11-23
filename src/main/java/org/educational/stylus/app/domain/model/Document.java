package org.educational.stylus.app.domain.model;

import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    private UUID id;
    private String filename;
    private String folderPath;
    private Instant createdAt;
}