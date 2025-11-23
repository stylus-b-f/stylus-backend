package org.educational.stylus.app.dto.document;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CreateDocumentDTO {
    private UUID id;
    private String filename;
    private String folderPath;
}