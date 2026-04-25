package org.example.inventory;

import jakarta.persistence.EntityManager;
import org.example.inventory.config.PersistenceManager;

import java.net.URL;
import java.util.Enumeration;
import java.util.List;

public class PersistenceSmokeMain {
    public static void main(String[] args) {
        try {
            Enumeration<URL> resources = Thread.currentThread().getContextClassLoader()
                    .getResources("META-INF/persistence.xml");
            while (resources.hasMoreElements()) {
                System.out.println("PERSISTENCE_RESOURCE=" + resources.nextElement());
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }

        try (EntityManager entityManager = PersistenceManager.createEntityManager()) {
            List<?> tables = entityManager.createNativeQuery("SHOW TABLES").getResultList();
            System.out.println("JPA_OK");
            System.out.println("TABLE_COUNT=" + tables.size());
            for (Object table : tables) {
                System.out.println("TABLE=" + table);
            }
        }
    }
}
