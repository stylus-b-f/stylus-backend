package org.educational.stylus.app.persistent.mapper;

import org.educational.stylus.app.domain.model.Document;
import org.educational.stylus.app.dto.document.CreateDocumentDTO;
import org.educational.stylus.app.persistent.entity.DocumentEntity;

public class DocumentMapper {

    // Entity → Domain
    public static Document toDomain(DocumentEntity e) {
        if (e == null) return null;

        return Document.builder()
                .id(e.getId())
                .filename(e.getFilename())
                .folderPath(e.getFolderPath())
                .createdAt(e.getCreatedAt())
                .build();
    }

    // Domain → Entity
    public static DocumentEntity toEntity(Document d) {
        if (d == null) return null;

        return DocumentEntity.builder()
                .id(d.getId())
                .filename(d.getFilename())
                .folderPath(d.getFolderPath())
                .createdAt(d.getCreatedAt())
                .build();
    }

    // DTO → Domain
    public static Document fromCreateDTO(CreateDocumentDTO dto) {
        return Document.builder()
                .id(dto.getId())
                .filename(dto.getFilename())
                .folderPath(dto.getFolderPath())
                .createdAt(java.time.Instant.now())
                .build();
    }
}