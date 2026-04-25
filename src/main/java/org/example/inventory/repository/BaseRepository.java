package org.example.inventory.repository;

import jakarta.persistence.EntityManager;

public abstract class BaseRepository<T> {
    protected final EntityManager entityManager;
    private final Class<T> entityClass;

    protected BaseRepository(EntityManager entityManager, Class<T> entityClass) {
        this.entityManager = entityManager;
        this.entityClass = entityClass;
    }

    public T findById(Long id) {
        return entityManager.find(entityClass, id);
    }

    public T save(T entity) {
        return entityManager.merge(entity);
    }

    public void persist(T entity) {
        entityManager.persist(entity);
    }

    public void delete(T entity) {
        entityManager.remove(entity);
    }
}
