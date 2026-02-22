package com.kk.inventory_order_service.order;


import com.kk.inventory_order_service.order.dto.CreateOrderMapper;
import com.kk.inventory_order_service.order.dto.CreateOrderRequest;
import com.kk.inventory_order_service.order.dto.CreateOrderResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CreateOrderMapper createOrderMapper;

    @PostMapping
    public ResponseEntity<CreateOrderResponse> createOrder (@RequestBody CreateOrderRequest request) {

        Order order = orderService.createOrder(request.productId());
        return ResponseEntity.status(HttpStatus.CREATED).body(createOrderMapper.toDto(order));

    }


    @PostMapping("/{orderId}/cancel")
    public ResponseEntity<Void> cancelOrder (@PathVariable UUID orderId) {

        orderService.cancelOrder(orderId);
        return ResponseEntity.status(HttpStatus.OK).build();

    }


    @PostMapping("/{orderId}/confirm")
    public ResponseEntity<Void> confirmOrder (@PathVariable UUID orderId) {

        orderService.confirmOrder(orderId);
        return ResponseEntity.status(HttpStatus.OK).build();

    }



}
