package com.kk.inventory_order_service.order.dto;

import com.kk.inventory_order_service.order.Order;
import org.springframework.stereotype.Component;

@Component
public class CreateOrderMapper {

    public CreateOrderResponse toDto (Order order) {
        return new CreateOrderResponse(
                order.getOrderId(),
                order.getStatus().toString()
        );
    }

}
