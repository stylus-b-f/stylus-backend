package org.educational.stylus.app.api.page.schemas;

import lombok.Data;

@Data
public class UpdatePageRequest {
    private String userText;
    private Integer rating;
}

