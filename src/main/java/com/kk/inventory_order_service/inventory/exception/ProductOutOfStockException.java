package com.kk.inventory_order_service.inventory.exception;

public class ProductOutOfStockException extends RuntimeException{

    public ProductOutOfStockException(String message) {
        super(message);
    }

}
