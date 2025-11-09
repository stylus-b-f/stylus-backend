package org.educational.stylus.app.repositories.base;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

public class BaseRepositoryImpl implements BaseRepository {

    @PersistenceContext
    protected EntityManager em;

    @Override
    public EntityManager getEm() {
        return em;
    }

}
