package org.educational.stylus.app.api.document.schemas;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.util.Map;

@Data
@AllArgsConstructor
public class UploadDocumentResponse {

    private Map<String, Object> data;

}
