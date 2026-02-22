package com.kk.inventory_order_service.shared;


import com.kk.inventory_order_service.inventory.exception.InventoryNotFoundException;
import com.kk.inventory_order_service.inventory.exception.ProductOutOfStockException;
import com.kk.inventory_order_service.order.exception.OrderCancellationNotAllowedException;
import com.kk.inventory_order_service.order.exception.OrderConfirmationNotAllowedException;
import com.kk.inventory_order_service.order.exception.OrderNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(InventoryNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleInventoryNotFoundException (InventoryNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage()));
    }


    @ExceptionHandler(OrderNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderNotFoundException (OrderNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage()));
    }


    @ExceptionHandler(ProductOutOfStockException.class)
    public ResponseEntity<ApiErrorResponse> handleProductOutOfStockException (ProductOutOfStockException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiErrorResponse(HttpStatus.CONFLICT, exception.getMessage()));
    }


    @ExceptionHandler(OrderCancellationNotAllowedException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderCancellationNotAllowedException (OrderCancellationNotAllowedException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(HttpStatus.BAD_REQUEST, exception.getMessage()));
    }


    @ExceptionHandler(OrderConfirmationNotAllowedException.class)
    public ResponseEntity<ApiErrorResponse> handleOrderConfirmationNotAllowedException (OrderConfirmationNotAllowedException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiErrorResponse(HttpStatus.BAD_REQUEST, exception.getMessage()));
    }



}
