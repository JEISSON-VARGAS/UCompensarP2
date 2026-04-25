package org.example.inventory.repository;

import jakarta.persistence.EntityManager;
import org.example.inventory.entity.Customer;

import java.util.List;

public class CustomerRepository extends BaseRepository<Customer> {
    public CustomerRepository(EntityManager entityManager) {
        super(entityManager, Customer.class);
    }

    public List<Customer> findAll() {
        return entityManager.createQuery("select c from Customer c order by c.nombre", Customer.class)
                .getResultList();
    }
}
