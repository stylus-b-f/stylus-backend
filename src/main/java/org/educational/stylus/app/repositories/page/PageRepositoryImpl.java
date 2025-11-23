package org.educational.stylus.app.repositories.page;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.educational.stylus.app.domain.model.Page;
import org.educational.stylus.app.persistent.entity.PageEntity;
import org.educational.stylus.app.persistent.mapper.PageMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional
@Repository
public class PageRepositoryImpl implements PageRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public void save(Page page) {
        em.persist(PageMapper.toEntity(page));
    }

    @Override
    public List<Page> findByDocumentId(UUID documentId) {
        List<PageEntity> list = em.createQuery("""
                        SELECT p FROM PageEntity p 
                        WHERE p.documentId = :id 
                        ORDER BY p.pageNumber ASC
                        """, PageEntity.class)
                .setParameter("id", documentId)
                .getResultList();

        return list.stream()
                .map(PageMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Page> findById(UUID id) {
        PageEntity entity = em.find(PageEntity.class, id);
        return Optional.ofNullable(PageMapper.toDomain(entity));
    }

    @Override
    public void update(Page page) {
        em.merge(PageMapper.toEntity(page));
    }
}