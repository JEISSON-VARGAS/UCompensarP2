package org.example.inventory.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public final class PersistenceManager {
    // A single factory is reused across the app; each request opens its own EntityManager.
    private static final EntityManagerFactory ENTITY_MANAGER_FACTORY = buildEntityManagerFactory();

    private PersistenceManager() {
    }

    private static EntityManagerFactory buildEntityManagerFactory() {
        Map<String, Object> overrides = new HashMap<>();
        // Local defaults live in persistence.xml, but env vars make deployment portable.
        putIfPresent(overrides, "jakarta.persistence.jdbc.url", System.getenv("DB_URL"));
        putIfPresent(overrides, "jakarta.persistence.jdbc.user", System.getenv("DB_USER"));
        putIfPresent(overrides, "jakarta.persistence.jdbc.password", System.getenv("DB_PASSWORD"));
        return Persistence.createEntityManagerFactory("inventoryPU", overrides);
    }

    private static void putIfPresent(Map<String, Object> target, String key, String value) {
        if (value != null && !value.isBlank()) {
            target.put(key, value);
        }
    }

    public static EntityManager createEntityManager() {
        return ENTITY_MANAGER_FACTORY.createEntityManager();
    }
}
