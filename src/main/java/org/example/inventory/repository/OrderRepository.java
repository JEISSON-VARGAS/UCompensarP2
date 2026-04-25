package org.example.inventory.repository;

import jakarta.persistence.EntityManager;
import org.example.inventory.entity.CustomerOrder;

import java.util.List;

public class OrderRepository extends BaseRepository<CustomerOrder> {
    public OrderRepository(EntityManager entityManager) {
        super(entityManager, CustomerOrder.class);
    }

    public List<CustomerOrder> findAllDetailed() {
        return entityManager.createQuery(
                        "select distinct o from CustomerOrder o " +
                                "join fetch o.customer " +
                                "left join fetch o.details d " +
                                "left join fetch d.product " +
                                "order by o.fechaPedido desc, o.id desc", CustomerOrder.class)
                .getResultList();
    }

    public CustomerOrder findByIdDetailed(Long id) {
        return entityManager.createQuery(
                        "select distinct o from CustomerOrder o " +
                                "join fetch o.customer " +
                                "left join fetch o.details d " +
                                "left join fetch d.product " +
                                "where o.id = :id", CustomerOrder.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }
}
