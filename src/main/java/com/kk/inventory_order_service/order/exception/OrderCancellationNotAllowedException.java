package com.kk.inventory_order_service.order.exception;

public class OrderCancellationNotAllowedException extends RuntimeException{

    public OrderCancellationNotAllowedException(String message) {
        super(message);
    }

}
