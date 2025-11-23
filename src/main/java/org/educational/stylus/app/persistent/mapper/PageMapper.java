package org.educational.stylus.app.persistent.mapper;

import org.educational.stylus.app.domain.model.Page;
import org.educational.stylus.app.api.document.schemas.UploadDocumentResponse;
import org.educational.stylus.app.persistent.entity.PageEntity;

public class PageMapper {

    // Entity → Domain
    public static Page toDomain(PageEntity e) {
        if (e == null) return null;

        return Page.builder()
                .id(e.getId())
                .documentId(e.getDocumentId())
                .pageNumber(e.getPageNumber())
                .textGenerateAI(e.getTextGenerateAI())
                .userText(e.getUserText())
                .rating(e.getRating())
                .createdAt(e.getCreatedAt())
                .build();
    }

    // Domain → Entity
    public static PageEntity toEntity(Page p) {
        if (p == null) return null;

        return PageEntity.builder()
                .id(p.getId())
                .documentId(p.getDocumentId())
                .pageNumber(p.getPageNumber())
                .textGenerateAI(p.getTextGenerateAI())
                .userText(p.getUserText())
                .rating(p.getRating())
                .createdAt(p.getCreatedAt())
                .build();
    }

    // Domain → Response DTO (для API)
    public static UploadDocumentResponse.PageResponse toResponse(Page page) {
        if (page == null) return null;

        return UploadDocumentResponse.PageResponse.builder()
                .id(page.getId())
                .pageNumber(page.getPageNumber())
                .textGenerateAI(page.getTextGenerateAI())
                .userText(page.getUserText())
                .rating(page.getRating())
                .build();
    }
}