package org.example.inventory.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.inventory.dto.SupplierPayload;
import org.example.inventory.entity.Supplier;
import org.example.inventory.repository.SupplierRepository;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/suppliers/*")
public class SupplierServlet extends ApiServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        try (EntityManager em = entityManager()) {
            SupplierRepository supplierRepository = new SupplierRepository(em);
            if (id == null) {
                List<Map<String, Object>> suppliers = supplierRepository.findAll()
                        .stream()
                        .map(this::toMap)
                        .toList();
                sendJson(response, HttpServletResponse.SC_OK, suppliers);
                return;
            }
            Supplier supplier = supplierRepository.findById(id);
            if (supplier == null) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Proveedor no encontrado.");
                return;
            }
            sendJson(response, HttpServletResponse.SC_OK, toMap(supplier));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        SupplierPayload payload = readBody(request, SupplierPayload.class);
        try (EntityManager em = entityManager()) {
            SupplierRepository supplierRepository = new SupplierRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Supplier supplier = new Supplier();
                apply(payload, supplier);
                supplierRepository.persist(supplier);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_CREATED, toMap(supplier));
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
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id del proveedor.");
            return;
        }
        SupplierPayload payload = readBody(request, SupplierPayload.class);
        try (EntityManager em = entityManager()) {
            SupplierRepository supplierRepository = new SupplierRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Supplier supplier = supplierRepository.findById(id);
                if (supplier == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Proveedor no encontrado.");
                    return;
                }
                apply(payload, supplier);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, toMap(supplier));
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
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id del proveedor.");
            return;
        }
        try (EntityManager em = entityManager()) {
            SupplierRepository supplierRepository = new SupplierRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Supplier supplier = supplierRepository.findById(id);
                if (supplier == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Proveedor no encontrado.");
                    return;
                }
                supplierRepository.delete(supplier);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, Map.of("message", "Proveedor eliminado."));
            } catch (RuntimeException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "No fue posible eliminar el proveedor. Revise productos asociados.");
            }
        }
    }

    private void apply(SupplierPayload payload, Supplier supplier) {
        if (payload == null || isBlank(payload.nombre()) || isBlank(payload.contacto()) || isBlank(payload.telefono()) || isBlank(payload.email())) {
            throw new IllegalArgumentException("Todos los campos del proveedor son obligatorios.");
        }
        supplier.setNombre(payload.nombre().trim());
        supplier.setContacto(payload.contacto().trim());
        supplier.setTelefono(payload.telefono().trim());
        supplier.setEmail(payload.email().trim());
    }

    private Map<String, Object> toMap(Supplier supplier) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", supplier.getId());
        data.put("nombre", supplier.getNombre());
        data.put("contacto", supplier.getContacto());
        data.put("telefono", supplier.getTelefono());
        data.put("email", supplier.getEmail());
        return data;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
