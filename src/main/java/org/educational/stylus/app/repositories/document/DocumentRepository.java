package org.educational.stylus.app.repositories.document;

import org.educational.stylus.app.domain.model.Document;

import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository {
    void save(Document document);

    Optional<Document> findById(UUID id);
}