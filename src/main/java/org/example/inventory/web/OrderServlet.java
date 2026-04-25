package org.example.inventory.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.inventory.dto.OrderItemPayload;
import org.example.inventory.dto.OrderRequest;
import org.example.inventory.dto.OrderStatusPayload;
import org.example.inventory.entity.Customer;
import org.example.inventory.entity.CustomerOrder;
import org.example.inventory.entity.OrderDetail;
import org.example.inventory.entity.OrderStatus;
import org.example.inventory.entity.Product;
import org.example.inventory.repository.CustomerRepository;
import org.example.inventory.repository.OrderRepository;
import org.example.inventory.repository.ProductRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/orders/*")
public class OrderServlet extends ApiServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        try (EntityManager em = entityManager()) {
            OrderRepository orderRepository = new OrderRepository(em);
            if (id == null) {
                List<Map<String, Object>> orders = orderRepository.findAllDetailed()
                        .stream()
                        .map(this::toMap)
                        .toList();
                sendJson(response, HttpServletResponse.SC_OK, orders);
                return;
            }
            CustomerOrder order = orderRepository.findByIdDetailed(id);
            if (order == null) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Pedido no encontrado.");
                return;
            }
            sendJson(response, HttpServletResponse.SC_OK, toMap(order));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        OrderRequest payload = readBody(request, OrderRequest.class);
        if (payload == null || payload.customerId() == null || payload.items() == null || payload.items().isEmpty()) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el cliente y al menos un producto.");
            return;
        }
        try (EntityManager em = entityManager()) {
            CustomerRepository customerRepository = new CustomerRepository(em);
            ProductRepository productRepository = new ProductRepository(em);
            OrderRepository orderRepository = new OrderRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Customer customer = customerRepository.findById(payload.customerId());
                if (customer == null) {
                    throw new IllegalArgumentException("El cliente indicado no existe.");
                }

                CustomerOrder order = new CustomerOrder();
                order.setCustomer(customer);
                order.setFechaPedido(LocalDate.now());
                order.setEstado(OrderStatus.PENDIENTE);
                orderRepository.persist(order);

                // Each detail is persisted and the stock is discounted in the same transaction.
                for (OrderItemPayload item : payload.items()) {
                    if (item.productId() == null || item.cantidad() == null || item.cantidad() <= 0) {
                        throw new IllegalArgumentException("Cada item debe incluir producto y cantidad positiva.");
                    }
                    Product product = productRepository.findById(item.productId());
                    if (product == null) {
                        throw new IllegalArgumentException("Uno de los productos indicados no existe.");
                    }
                    if (product.getStock() < item.cantidad()) {
                        throw new IllegalArgumentException("Stock insuficiente para el producto " + product.getNombre() + ".");
                    }

                    product.setStock(product.getStock() - item.cantidad());
                    OrderDetail detail = new OrderDetail();
                    detail.setOrder(order);
                    detail.setProduct(product);
                    detail.setCantidad(item.cantidad());
                    detail.setPrecioUnitario(product.getPrecio());
                    order.getDetails().add(detail);
                    em.persist(detail);
                }

                tx.commit();
                CustomerOrder persisted = orderRepository.findByIdDetailed(order.getId());
                sendJson(response, HttpServletResponse.SC_CREATED, toMap(persisted));
            } catch (RuntimeException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            }
        }
    }

    @Override
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!endsWithSegment(request.getPathInfo(), "status")) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Use /api/orders/{id}/status para actualizar el estado.");
            return;
        }
        String path = request.getPathInfo();
        Long id = parseId(path.substring(0, path.lastIndexOf("/status")));
        if (id == null) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id del pedido.");
            return;
        }
        OrderStatusPayload payload = readBody(request, OrderStatusPayload.class);
        try (EntityManager em = entityManager()) {
            OrderRepository orderRepository = new OrderRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                CustomerOrder order = orderRepository.findById(id);
                if (order == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Pedido no encontrado.");
                    return;
                }
                if (payload == null || payload.estado() == null || payload.estado().isBlank()) {
                    throw new IllegalArgumentException("Debe indicar el nuevo estado.");
                }
                order.setEstado(OrderStatus.valueOf(payload.estado().trim().toUpperCase()));
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, Map.of("message", "Estado actualizado.", "estado", order.getEstado()));
            } catch (IllegalArgumentException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Estado no válido. Use PENDIENTE, EN_PROCESO o ENTREGADO.");
            }
        }
    }

    private Map<String, Object> toMap(CustomerOrder order) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", order.getId());
        data.put("fechaPedido", order.getFechaPedido());
        data.put("estado", order.getEstado());
        data.put("customer", Map.of(
                "id", order.getCustomer().getId(),
                "nombre", order.getCustomer().getNombre(),
                "email", order.getCustomer().getEmail()
        ));
        data.put("items", order.getDetails().stream().map(detail -> Map.of(
                "id", detail.getId(),
                "productId", detail.getProduct().getId(),
                "producto", detail.getProduct().getNombre(),
                "cantidad", detail.getCantidad(),
                "precioUnitario", detail.getPrecioUnitario(),
                "subtotal", detail.getPrecioUnitario().multiply(java.math.BigDecimal.valueOf(detail.getCantidad()))
        )).toList());
        // The response returns an aggregated total so the frontend does not recalculate business values.
        data.put("total", order.getDetails().stream()
                .map(detail -> detail.getPrecioUnitario().multiply(java.math.BigDecimal.valueOf(detail.getCantidad())))
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        return data;
    }
}
