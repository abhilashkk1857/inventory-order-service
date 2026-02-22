package com.kk.inventory_order_service.order.dto;

import java.util.UUID;

public record CreateOrderRequest(
        UUID productId
) {
}
