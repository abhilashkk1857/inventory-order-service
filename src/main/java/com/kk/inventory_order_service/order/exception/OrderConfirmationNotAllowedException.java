package com.kk.inventory_order_service.order.exception;

public class OrderConfirmationNotAllowedException extends RuntimeException{

    public OrderConfirmationNotAllowedException(String message) {
        super(message);
    }

}
