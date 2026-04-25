package org.example.inventory.web;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.inventory.dto.ProductPayload;
import org.example.inventory.entity.Product;
import org.example.inventory.entity.Supplier;
import org.example.inventory.repository.ProductRepository;
import org.example.inventory.repository.SupplierRepository;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/products/*")
public class ProductServlet extends ApiServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long id = parseId(request.getPathInfo());
        try (EntityManager em = entityManager()) {
            ProductRepository productRepository = new ProductRepository(em);
            if (id == null) {
                List<Map<String, Object>> products = productRepository.findAllWithSupplier()
                        .stream()
                        .map(this::toMap)
                        .toList();
                sendJson(response, HttpServletResponse.SC_OK, products);
                return;
            }
            Product product = productRepository.findByIdWithSupplier(id);
            if (product == null) {
                sendError(response, HttpServletResponse.SC_NOT_FOUND, "Producto no encontrado.");
                return;
            }
            sendJson(response, HttpServletResponse.SC_OK, toMap(product));
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        ProductPayload payload = readBody(request, ProductPayload.class);
        try (EntityManager em = entityManager()) {
            ProductRepository productRepository = new ProductRepository(em);
            SupplierRepository supplierRepository = new SupplierRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Supplier supplier = supplierRepository.findById(payload.supplierId());
                if (supplier == null) {
                    throw new IllegalArgumentException("El proveedor indicado no existe.");
                }
                Product product = new Product();
                apply(payload, product, supplier);
                productRepository.persist(product);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_CREATED, toMap(product));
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
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id del producto.");
            return;
        }
        ProductPayload payload = readBody(request, ProductPayload.class);
        try (EntityManager em = entityManager()) {
            ProductRepository productRepository = new ProductRepository(em);
            SupplierRepository supplierRepository = new SupplierRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Product product = productRepository.findById(id);
                if (product == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Producto no encontrado.");
                    return;
                }
                Supplier supplier = supplierRepository.findById(payload.supplierId());
                if (supplier == null) {
                    throw new IllegalArgumentException("El proveedor indicado no existe.");
                }
                apply(payload, product, supplier);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, toMap(product));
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
            sendError(response, HttpServletResponse.SC_BAD_REQUEST, "Debe indicar el id del producto.");
            return;
        }
        try (EntityManager em = entityManager()) {
            ProductRepository productRepository = new ProductRepository(em);
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                Product product = productRepository.findById(id);
                if (product == null) {
                    rollbackQuietly(tx);
                    sendError(response, HttpServletResponse.SC_NOT_FOUND, "Producto no encontrado.");
                    return;
                }
                productRepository.delete(product);
                tx.commit();
                sendJson(response, HttpServletResponse.SC_OK, Map.of("message", "Producto eliminado."));
            } catch (RuntimeException ex) {
                rollbackQuietly(tx);
                sendError(response, HttpServletResponse.SC_BAD_REQUEST, "No fue posible eliminar el producto. Revise pedidos asociados.");
            }
        }
    }

    private void apply(ProductPayload payload, Product product, Supplier supplier) {
        if (payload == null || isBlank(payload.nombre()) || isBlank(payload.descripcion()) || payload.precio() == null
                || payload.stock() == null || payload.stock() < 0) {
            throw new IllegalArgumentException("Todos los campos del producto son obligatorios y el stock no puede ser negativo.");
        }
        if (payload.precio().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }
        product.setNombre(payload.nombre().trim());
        product.setDescripcion(payload.descripcion().trim());
        product.setPrecio(payload.precio());
        product.setStock(payload.stock());
        product.setSupplier(supplier);
    }

    private Map<String, Object> toMap(Product product) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", product.getId());
        data.put("nombre", product.getNombre());
        data.put("descripcion", product.getDescripcion());
        data.put("precio", product.getPrecio());
        data.put("stock", product.getStock());
        data.put("supplierId", product.getSupplier().getId());
        data.put("supplierNombre", product.getSupplier().getNombre());
        return data;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
