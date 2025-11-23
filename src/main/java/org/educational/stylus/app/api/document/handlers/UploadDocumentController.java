package org.educational.stylus.app.api.document.handlers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.educational.stylus.app.api.document.schemas.UploadDocumentRequest;
import org.educational.stylus.app.api.document.schemas.UploadDocumentResponse;
import org.educational.stylus.app.use_case.document.UploadDocumentUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/documents")
public class UploadDocumentController {

    private final UploadDocumentUseCase uploadDocumentUseCase;

    @PostMapping(value = "/upload", consumes = "multipart/form-data")
    public ResponseEntity<UploadDocumentResponse> uploadDocument(
            @Valid @ModelAttribute UploadDocumentRequest request) {
        try {
            UploadDocumentResponse response = uploadDocumentUseCase.execute(request);
            return ResponseEntity.ok(response);

        } catch (MultipartException e) {
            return ResponseEntity.badRequest().build();

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}