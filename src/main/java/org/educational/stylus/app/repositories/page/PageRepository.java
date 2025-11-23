package org.educational.stylus.app.repositories.page;

import org.educational.stylus.app.domain.model.Page;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PageRepository {
    void save(Page page);

    List<Page> findByDocumentId(UUID documentId);

    Optional<Page> findById(UUID id);

    void update(Page page);
}