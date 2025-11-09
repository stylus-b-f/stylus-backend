package org.educational.stylus.app.repositories.base;

import jakarta.persistence.EntityManager;

public interface BaseRepository {

    EntityManager getEm();
}
