package com.kk.inventory_order_service.inventory.exception;

public class InventoryNotFoundException extends RuntimeException{

    public InventoryNotFoundException (String message) {
        super(message);
    }

}
