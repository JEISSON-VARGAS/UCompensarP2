package org.example.inventory.repository;

import jakarta.persistence.EntityManager;
import org.example.inventory.entity.Product;

import java.util.List;

public class ProductRepository extends BaseRepository<Product> {
    public ProductRepository(EntityManager entityManager) {
        super(entityManager, Product.class);
    }

    public List<Product> findAllWithSupplier() {
        return entityManager.createQuery(
                        "select p from Product p join fetch p.supplier order by p.nombre", Product.class)
                .getResultList();
    }

    public Product findByIdWithSupplier(Long id) {
        return entityManager.createQuery(
                        "select p from Product p join fetch p.supplier where p.id = :id", Product.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
