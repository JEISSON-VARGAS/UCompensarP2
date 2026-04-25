package org.example.inventory.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.inventory.dto.DeliveryPayload;
import org.example.inventory.entity.CustomerOrder;
import org.example.inventory.entity.DeliveryHistory;
import org.example.inventory.entity.OrderStatus;
import org.example.inventory.repository.DeliveryRepository;
import org.example.inventory.repository.OrderRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/deliveries/*")
public class DeliveryServlet extends ApiServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String customerIdParam = request.getParameter("customerId");
        try (EntityManager em = entityManager()) {
            DeliveryRepository deliveryRepository = new DeliveryRepository(em);
            List<DeliveryHistory> deliveries;
            if (customerIdParam != null && !customerIdParam.isBlank()) {
                Long customerId = Long.parseLong(customerIdParam);
                deliveries = deliveryRepository.findByCustomerId(customerId);
            } else {
                deliveries = deliveryRepository.findAllWithCustomer();
            }
            sendJson(response, HttpServletResponse.SC_OK, deliveries.stream().map(this::toMap).toList());
        } catch (NumberFormatException ex) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "El customerId debe ser numérico.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        DeliveryPayload payload = readBody(request, DeliveryPayload.class);
        if (payload == null || payload.orderId() == null || payload.fechaEntrega() == null || payload.estadoEntrega() == null || payload.estadoEntrega().isBlank()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar pedido, fecha y estado de entrega.");
            return;
        }
        try (EntityManager em = entityManager()) {
            DeliveryRepository deliveryRepository = new DeliveryRepository(em);
            OrderRepository orderRepository = new OrderRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                CustomerOrder order = orderRepository.findById(payload.orderId());
                if (order == null) {
                    throw new IllegalArgumentException("El pedido indicado no existe.");
                }
                DeliveryHistory delivery = new DeliveryHistory();
                delivery.setOrder(order);
                delivery.setFechaEntrega(payload.fechaEntrega());
                delivery.setEstadoEntrega(payload.estadoEntrega().trim());
                deliveryRepository.persist(delivery);
                // A delivered shipment closes the order lifecycle from the delivery module.
                if ("entregado".equalsIgnoreCase(payload.estadoEntrega().trim())) {
                    order.setEstado(OrderStatus.ENTREGADO);
                }
                tx.commit();
                sendJson(response, HttpServletResponse.SC_CREATED, toMap(delivery));
            } catch (RuntimeException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            }
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        if (id == null) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id de la entrega.");
            return;
        }
        DeliveryPayload payload = readBody(request, DeliveryPayload.class);
        try (EntityManager em = entityManager()) {
            DeliveryRepository deliveryRepository = new DeliveryRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                DeliveryHistory delivery = deliveryRepository.findById(id);
                if (delivery == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Entrega no encontrada.");
                    return;
                }
                if (payload.fechaEntrega() != null) {
                    delivery.setFechaEntrega(payload.fechaEntrega());
                }
                if (payload.estadoEntrega() != null && !payload.estadoEntrega().isBlank()) {
                    delivery.setEstadoEntrega(payload.estadoEntrega().trim());
                    // Keep order status aligned when the delivery record is updated later.
                    if ("entregado".equalsIgnoreCase(payload.estadoEntrega().trim())) {
                        delivery.getOrder().setEstado(OrderStatus.ENTREGADO);
                    }
                }
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, toMap(delivery));
            } catch (RuntimeException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            }
        }
    }

    private Map<String, Object> toMap(DeliveryHistory delivery) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", delivery.getId());
        data.put("fechaEntrega", delivery.getFechaEntrega());
        data.put("estadoEntrega", delivery.getEstadoEntrega());
        data.put("pedidoId", delivery.getOrder().getId());
        data.put("pedidoEstado", delivery.getOrder().getEstado());
        data.put("cliente", delivery.getOrder().getCustomer().getNombre());
        return data;
    }
}
