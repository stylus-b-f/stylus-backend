package org.educational.stylus.app.api.document.handlers;

import lombok.RequiredArgsConstructor;
import org.educational.stylus.app.api.models.ApiResponse;
import org.educational.stylus.app.api.document.schemas.UploadDocumentResponse;
import org.educational.stylus.app.enums.ErrorCode;
import org.educational.stylus.app.use_case.document.UploadDocumentUseCase;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.*;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class UploadDocumentController {

    private final UploadDocumentUseCase useCase;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadDocumentResponse>> uploadDocuments(
            @RequestPart("files") MultipartFile[] files
    ) throws Exception {

        if (files == null || files.length == 0) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(ErrorCode.BAD_REQUEST, "No files provided", null)
            );
        }

        List<String> filePaths = new ArrayList<>();
        String uploadPath = "/app/uploads/";

        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;

            String originalName = Objects.requireNonNull(file.getOriginalFilename());
            String newName = UUID.randomUUID() + "_" + originalName;
            File destination = new File(uploadDir, newName);

            try (InputStream in = file.getInputStream();
                 OutputStream out = new FileOutputStream(destination)) {
                in.transferTo(out);
            }

            filePaths.add(destination.getAbsolutePath());
        }

        UploadDocumentResponse data = useCase.execute(filePaths);

        ApiResponse<UploadDocumentResponse> response =
                new ApiResponse<>(ErrorCode.SUCCESS, "Success", data);

        return ResponseEntity
                .ok()
                .contentType(MediaType.APPLICATION_JSON_UTF8)
                .body(response);
    }
}