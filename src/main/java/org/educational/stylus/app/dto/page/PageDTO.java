package org.educational.stylus.app.dto.page;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class PageDTO {
    private UUID id;
    private UUID documentId;
    private int pageNumber;
    private String textGenerateAI;
    private String userText;
    private Integer rating;
}