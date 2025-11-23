package org.educational.stylus.app.use_case.page;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.educational.stylus.app.api.page.schemas.UpdatePageRequest;
import org.educational.stylus.app.domain.model.Page;
import org.educational.stylus.app.repositories.page.PageRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UpdatePageUseCase {

    private final PageRepository pageRepository;

    public Page execute(UUID pageId, Integer rating, String userText) {

        // 1. Ищем одну страницу
        Page page = pageRepository.findById(pageId)
                .orElseThrow(() -> new RuntimeException("Page not found"));

        UUID documentId = page.getDocumentId();

        // 2. Загружаем все страницы документа
        List<Page> pages = pageRepository.findByDocumentId(documentId);

        // 3. Проставляем один и тот же рейтинг ВСЕМ страницам
        for (Page p : pages) {

            if (rating != null) {
                p.setRating(rating);
            }

            // userText — только на выбранную страницу
            if (p.getId().equals(pageId) && userText != null) {
                p.setUserText(userText);
            }

            pageRepository.update(p);
        }

        return pageRepository.findById(pageId).get();
    }
}