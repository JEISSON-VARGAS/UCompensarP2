package org.example.inventory.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.inventory.dto.CustomerPayload;
import org.example.inventory.entity.Customer;
import org.example.inventory.repository.CustomerRepository;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/customers/*")
public class CustomerServlet extends ApiServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        try (EntityManager em = entityManager()) {
            CustomerRepository customerRepository = new CustomerRepository(em);
            if (id == null) {
                List<Map<String, Object>> customers = customerRepository.findAll()
                        .stream()
                        .map(this::toMap)
                        .toList();
                sendJson(response, HttpServletResponse.SC_OK, customers);
                return;
            }
            Customer customer = customerRepository.findById(id);
            if (customer == null) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Cliente no encontrado.");
                return;
            }
            sendJson(response, HttpServletResponse.SC_OK, toMap(customer));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        CustomerPayload payload = readBody(request, CustomerPayload.class);
        try (EntityManager em = entityManager()) {
            CustomerRepository customerRepository = new CustomerRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Customer customer = new Customer();
                apply(payload, customer);
                customerRepository.persist(customer);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_CREATED, toMap(customer));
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
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id del cliente.");
            return;
        }
        CustomerPayload payload = readBody(request, CustomerPayload.class);
        try (EntityManager em = entityManager()) {
            CustomerRepository customerRepository = new CustomerRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Customer customer = customerRepository.findById(id);
                if (customer == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Cliente no encontrado.");
                    return;
                }
                apply(payload, customer);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, toMap(customer));
            } catch (RuntimeException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, ex.getMessage());
            }
        }
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        if (id == null) {
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id del cliente.");
            return;
        }
        try (EntityManager em = entityManager()) {
            CustomerRepository customerRepository = new CustomerRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Customer customer = customerRepository.findById(id);
                if (customer == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Cliente no encontrado.");
                    return;
                }
                customerRepository.delete(customer);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, Map.of("message", "Cliente eliminado."));
            } catch (RuntimeException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "No fue posible eliminar el cliente. Revise pedidos asociados.");
            }
        }
    }

    private void apply(CustomerPayload payload, Customer customer) {
        if (payload == null || isBlank(payload.nombre()) || isBlank(payload.direccion())
                || isBlank(payload.telefono()) || isBlank(payload.email())) {
            throw new IllegalArgumentException("Todos los campos del cliente son obligatorios.");
        }
        customer.setNombre(payload.nombre().trim());
        customer.setDireccion(payload.direccion().trim());
        customer.setTelefono(payload.telefono().trim());
        customer.setEmail(payload.email().trim());
    }

    private Map<String, Object> toMap(Customer customer) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", customer.getId());
        data.put("nombre", customer.getNombre());
        data.put("direccion", customer.getDireccion());
        data.put("telefono", customer.getTelefono());
        data.put("email", customer.getEmail());
        return data;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
