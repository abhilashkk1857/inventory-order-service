package com.kk.inventory_order_service.order;

import com.kk.inventory_order_service.inventory.Inventory;
import com.kk.inventory_order_service.inventory.exception.InventoryNotFoundException;
import com.kk.inventory_order_service.inventory.InventoryRepository;
import com.kk.inventory_order_service.inventory.exception.ProductOutOfStockException;
import com.kk.inventory_order_service.order.exception.OrderCancellationNotAllowedException;
import com.kk.inventory_order_service.order.exception.OrderConfirmationNotAllowedException;
import com.kk.inventory_order_service.order.exception.OrderNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final InventoryRepository inventoryRepository;
    private final OrderRepository orderRepository;


    @Transactional
    public Order createOrder (UUID productId) {

        Inventory inventory = inventoryRepository.findByIdWithLock(productId)
                .orElseThrow(() -> new InventoryNotFoundException("Product Not Found in the Inventory!"));


        if (inventory.getStockAvailable() <= 0) {
            throw new ProductOutOfStockException("Product is out of Stock!!");
        }

        inventory.setStockAvailable(inventory.getStockAvailable() - 1);


        Order order = Order.builder()
                .productId(productId)
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .build();

        return orderRepository.save(order);

    }


    @Transactional
    public void cancelOrder (UUID orderId) {

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order Not Found"));

        if (order.getStatus() != OrderStatus.CREATED) {
            throw new OrderCancellationNotAllowedException("Order can't be cancelled in state : " + order.getStatus());
        }

        Inventory inventory = inventoryRepository.findByIdWithLock(order.getProductId())
                .orElseThrow(() -> new InventoryNotFoundException("Product not found in the Inventory!"));

        inventory.setStockAvailable(inventory.getStockAvailable() + 1);
        order.setStatus(OrderStatus.CANCELLED);

    }


    @Transactional
    public void confirmOrder (UUID orderId) {

        Order order = orderRepository.findByIdWithLock(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with the id : " + orderId));


        if (order.getStatus() != OrderStatus.CREATED) {
            throw new OrderConfirmationNotAllowedException("Order can't be confirmed in the state : " + order.getStatus());
        }

        order.setStatus(OrderStatus.CONFIRMED);

    }

}
