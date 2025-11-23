package org.educational.stylus.app.api.document.schemas;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class UploadDocumentRequest {

    @NotNull(message = "file не может быть null")
    private MultipartFile file;

    @NotBlank(message = "filename не может быть пустым")
    private String filename;
}