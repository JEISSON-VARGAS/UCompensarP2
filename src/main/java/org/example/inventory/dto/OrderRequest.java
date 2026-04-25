package org.example.inventory.dto;

import java.util.List;

public record OrderRequest(Long customerId, List<OrderItemPayload> items) {
}
