package org.educational.stylus.app.use_case.document;

import lombok.RequiredArgsConstructor;
import org.educational.stylus.app.api.document.schemas.UploadDocumentResponse;
import org.educational.stylus.app.utils.PythonExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UploadDocumentUseCase {

    private final PythonExecutor pythonExecutor;

    public UploadDocumentResponse execute(List<String> filePaths) {
        try {
            Map<String, Object> result = pythonExecutor.runOcrScript(filePaths);
            return new UploadDocumentResponse(result);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка при обработке документа: " + e.getMessage(), e);
        }
    }

}