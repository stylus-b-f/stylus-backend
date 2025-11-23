package org.educational.stylus.app.api.document.schemas;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class GetDocumentResponse {

    private UUID id;
    private String filename;
    private String folderPath;
    private List<PageItem> pages;

    @Data
    @Builder
    public static class PageItem {
        private UUID id;
        private int pageNumber;
        private String textGenerateAI;
        private String userText;
        private Integer rating;
    }
}