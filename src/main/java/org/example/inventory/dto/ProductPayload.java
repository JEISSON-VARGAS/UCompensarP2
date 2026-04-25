package org.example.inventory.dto;

import java.math.BigDecimal;

public record ProductPayload(String nombre, String descripcion, BigDecimal precio, Integer stock, Long supplierId) {
}
