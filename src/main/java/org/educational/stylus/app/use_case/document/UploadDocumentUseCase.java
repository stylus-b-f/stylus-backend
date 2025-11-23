package org.educational.stylus.app.use_case.document;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.educational.stylus.app.api.document.schemas.UploadDocumentRequest;
import org.educational.stylus.app.api.document.schemas.UploadDocumentResponse;
import org.educational.stylus.app.domain.model.Document;
import org.educational.stylus.app.domain.model.Page;
import org.educational.stylus.app.repositories.document.DocumentRepository;
import org.educational.stylus.app.repositories.page.PageRepository;
import org.educational.stylus.app.services.FileStorageService;
import org.educational.stylus.app.utils.PythonExecutor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadDocumentUseCase {

    private final DocumentRepository documentRepository;
    private final PageRepository pageRepository;
    private final FileStorageService fileStorageService;
    private final PythonExecutor pythonExecutor;

    @Transactional
    public UploadDocumentResponse execute(UploadDocumentRequest request) throws Exception {

        UUID documentId = UUID.randomUUID();
        byte[] fileBytes = request.getFile().getBytes();
        String filename = request.getFile().getOriginalFilename();

        // 1. Создаём папку
        String folderPath = fileStorageService.createDocumentFolder(documentId);

        // 2. Сохраняем файл
        String savedFilePath = fileStorageService.saveFile(folderPath, filename, fileBytes);

        // 3. Запускаем OCR
        List<String> filePaths = List.of(savedFilePath);
        Map<String, Object> ocrResult = pythonExecutor.runOcrScript(filePaths);

        // =====================================================================
        // 4. Пытаемся извлечь данные страниц (Python возвращает map, не список)
        // =====================================================================

        if (ocrResult == null || ocrResult.isEmpty()) {
            throw new RuntimeException("OCR result is empty or null");
        }

        // Python возвращает: { "filename.png": { "1": "...", "2": "..." } }
        Map.Entry<String, Object> entry = ocrResult.entrySet().iterator().next();

        Map<String, Object> pagesMap = (Map<String, Object>) entry.getValue();
        if (pagesMap == null) {
            throw new RuntimeException("OCR pages map is null");
        }

        List<Map<String, Object>> pagesData = new ArrayList<>();

        for (Map.Entry<String, Object> p : pagesMap.entrySet()) {
            Map<String, Object> pageObj = new HashMap<>();
            pageObj.put("pageNumber", Integer.parseInt(p.getKey()));
            pageObj.put("text_generate_ai", p.getValue());
            pagesData.add(pageObj);
        }

        // сортируем по номеру страницы
        pagesData.sort(Comparator.comparingInt(a -> (int) a.get("pageNumber")));

        // =====================================================================
        // 5. Сохраняем Document
        // =====================================================================

        Document document = Document.builder()
                .id(documentId)
                .filename(filename)
                .folderPath(folderPath)
                .createdAt(Instant.now())
                .build();

        documentRepository.save(document);

        // =====================================================================
        // 6. Сохраняем Page
        // =====================================================================

        List<UploadDocumentResponse.PageResponse> responsePages = new ArrayList<>();

        for (Map<String, Object> item : pagesData) {

            UUID pageId = UUID.randomUUID();

            int pageNumber = (int) item.get("pageNumber");
            String textAI = (String) item.get("text_generate_ai");

            Page page = Page.builder()
                    .id(pageId)
                    .documentId(documentId)
                    .pageNumber(pageNumber)
                    .textGenerateAI(textAI)
                    .userText(null)
                    .rating(null)
                    .createdAt(Instant.now())
                    .build();

            pageRepository.save(page);

            responsePages.add(
                    UploadDocumentResponse.PageResponse.builder()
                            .id(pageId)
                            .pageNumber(pageNumber)
                            .textGenerateAI(textAI)
                            .userText(null)
                            .rating(null)
                            .build()
            );
        }

        // =====================================================================
        // 7. Формируем финальный ответ
        // =====================================================================

        return UploadDocumentResponse.builder()
                .documentId(documentId)
                .filename(filename)
                .pages(responsePages)
                .build();
    }
}