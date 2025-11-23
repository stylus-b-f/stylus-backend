package org.educational.stylus.app.repositories.document;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.educational.stylus.app.domain.model.Document;
import org.educational.stylus.app.persistent.entity.DocumentEntity;
import org.educational.stylus.app.persistent.mapper.DocumentMapper;
import org.educational.stylus.app.repositories.document.DocumentRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class DocumentRepositoryImpl implements DocumentRepository {

    @PersistenceContext
    private final EntityManager em;

    @Transactional
    @Override
    public void save(Document document) {
        DocumentEntity entity = DocumentMapper.toEntity(document);
        em.persist(entity);
    }

    @Override
    public Optional<Document> findById(UUID id) {
        DocumentEntity entity = em.find(DocumentEntity.class, id);
        return Optional.ofNullable(DocumentMapper.toDomain(entity));
    }
}