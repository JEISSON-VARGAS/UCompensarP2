package org.example.inventory.dto;

import java.time.LocalDate;

public record DeliveryPayload(Long orderId, LocalDate fechaEntrega, String estadoEntrega) {
}
