package com.kk.inventory_order_service;


import com.kk.inventory_order_service.inventory.Inventory;
import com.kk.inventory_order_service.inventory.InventoryRepository;
import com.kk.inventory_order_service.order.Order;
import com.kk.inventory_order_service.order.OrderRepository;
import com.kk.inventory_order_service.order.OrderService;
import com.kk.inventory_order_service.order.OrderStatus;
import com.kk.inventory_order_service.product.Product;
import com.kk.inventory_order_service.product.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class TestDataSetup {

    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderService orderService;
    private final OrderRepository orderRepository;

    //    (propagation = Propagation.REQUIRES_NEW)
    @Transactional
    UUID createProductWithInventory () {

        Product product = Product.builder()
                .name("GPU")
                .price(BigDecimal.valueOf(50000))
                .build();
        product = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .product(product)
                .stockAvailable(1)
                .build();

        inventoryRepository.save(inventory);

        return product.getProductId();
    }



    @Transactional
    UUID createOrderWithProductAndInventory () {

        Product product = Product.builder()
                .name("GPU")
                .price(BigDecimal.valueOf(50000))
                .build();
        product = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .product(product)
                .stockAvailable(1)
                .build();

        inventoryRepository.save(inventory);

        Order order = orderService.createOrder(product.getProductId());

        return order.getOrderId();
    }


    @Transactional
    UUID createExpiredOrderWithInventory() {

        Product product = Product.builder()
                .name("GPU")
                .price(BigDecimal.valueOf(50000))
                .build();

        product = productRepository.save(product);

        Inventory inventory = Inventory.builder()
                .product(product)
                .stockAvailable(1)
                .build();

        inventoryRepository.save(inventory);


        Order order = Order.builder()
                .productId(product.getProductId())
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now().minusMinutes(15))
                .expiresAt(LocalDateTime.now().minusMinutes(5))
                .build();

        orderRepository.save(order);
        inventory.setStockAvailable(inventory.getStockAvailable() - 1);

        return order.getOrderId();
    }

}
