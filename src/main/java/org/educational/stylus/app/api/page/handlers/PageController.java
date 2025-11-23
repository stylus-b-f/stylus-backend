package org.educational.stylus.app.api.page.handlers;

import lombok.RequiredArgsConstructor;
import org.educational.stylus.app.api.document.schemas.UploadDocumentResponse;
import org.educational.stylus.app.api.page.schemas.UpdatePageRequest;
import org.educational.stylus.app.domain.model.Page;
import org.educational.stylus.app.persistent.mapper.PageMapper;
import org.educational.stylus.app.use_case.page.UpdatePageUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/pages")
public class PageController {

    private final UpdatePageUseCase updatePageUseCase;

    @PatchMapping("/{pageId}")
    public ResponseEntity<UploadDocumentResponse.PageResponse> updatePage(
            @PathVariable UUID pageId,
            @RequestBody UpdatePageRequest request
    ) {

        Page updated = updatePageUseCase.execute(
                pageId,
                request.getRating(),
                request.getUserText()
        );

        return ResponseEntity.ok(PageMapper.toResponse(updated));
    }

}