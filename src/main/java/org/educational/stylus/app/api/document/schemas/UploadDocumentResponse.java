package org.educational.stylus.app.api.document.schemas;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class UploadDocumentResponse {

    private UUID documentId;
    private String filename;

    private List<PageResponse> pages;

    @Data
    @Builder
    public static class PageResponse {
        private UUID id;
        private int pageNumber;
        private String textGenerateAI;
        private String userText;
        private Integer rating;
    }
}