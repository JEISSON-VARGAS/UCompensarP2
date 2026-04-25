package org.example.inventory.repository;

import jakarta.persistence.EntityManager;
import org.example.inventory.entity.DeliveryHistory;

import java.util.List;

public class DeliveryRepository extends BaseRepository<DeliveryHistory> {
    public DeliveryRepository(EntityManager entityManager) {
        super(entityManager, DeliveryHistory.class);
    }

    public List<DeliveryHistory> findAllWithCustomer() {
        return entityManager.createQuery(
                        "select d from DeliveryHistory d " +
                                "join fetch d.order o " +
                                "join fetch o.customer " +
                                "order by d.fechaEntrega desc, d.id desc", DeliveryHistory.class)
                .getResultList();
    }

    public List<DeliveryHistory> findByCustomerId(Long customerId) {
        return entityManager.createQuery(
                        "select d from DeliveryHistory d " +
                                "join fetch d.order o " +
                                "join fetch o.customer c " +
                                "where c.id = :customerId " +
                                "order by d.fechaEntrega desc, d.id desc", DeliveryHistory.class)
                .setParameter("customerId", customerId)
                .getResultList();
    }
}
