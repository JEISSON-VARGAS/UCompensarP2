package org.example.inventory.repository;

import jakarta.persistence.EntityManager;
import org.example.inventory.entity.Supplier;

import java.util.List;

public class SupplierRepository extends BaseRepository<Supplier> {
    public SupplierRepository(EntityManager entityManager) {
        super(entityManager, Supplier.class);
    }

    public List<Supplier> findAll() {
        return entityManager.createQuery("select s from Supplier s order by s.nombre", Supplier.class)
                .getResultList();
    }
}
