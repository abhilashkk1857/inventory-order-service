package com.kk.inventory_order_service;


import com.kk.inventory_order_service.inventory.Inventory;
import com.kk.inventory_order_service.inventory.InventoryRepository;
import com.kk.inventory_order_service.order.*;
import com.kk.inventory_order_service.product.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;


@Testcontainers
@SpringBootTest
public class OrderConcurrencyTest {


    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test")
                    .withPassword("test");
    @Autowired
    private OrderExpiryScheduler orderExpiryScheduler;


    @DynamicPropertySource
    static void configureProperties (DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }



    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private InventoryRepository inventoryRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private TestDataSetup testDataSetup;

    @Test
    void shouldPreventOversellingUnderConcurrentOrders () throws InterruptedException {


        UUID productId = testDataSetup.createProductWithInventory();

        int threadCount = 20;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);


        for (int i=0; i<threadCount; i++) {

            executorService.submit( () -> {
                try {
                    startLatch.await();
                    orderService.createOrder(productId);
                }
                catch (Exception ignored) {

                }
                finally {
                    doneLatch.countDown();
                }
            });

        }

        startLatch.countDown();
        doneLatch.await();


        assertEquals(1, orderRepository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.CREATED)
                .count()
        );

        Inventory updatedInventory = inventoryRepository.findById(productId).orElseThrow();

        assertEquals(0, updatedInventory.getStockAvailable());

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);

    }


    @Test
    void shouldPreventStockLeakingUnderConcurrentCancellation () throws InterruptedException {

        UUID orderId = testDataSetup.createOrderWithProductAndInventory();

        int threadCount = 20;

        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);


        for (int i=0; i<threadCount; i++) {

            executorService.submit( () -> {

                try {
                    startLatch.await();
                    orderService.cancelOrder(orderId);
                }
                catch (Exception ignore) {

                }
                finally {
                    doneLatch.countDown();
                }

            });

        }


        startLatch.countDown();
        doneLatch.await();

        Order order = orderRepository.findById(orderId).orElseThrow();
        Inventory inventory = inventoryRepository.findById(order.getProductId()).orElseThrow();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(1, inventory.getStockAvailable());

        executorService.shutdown();

    }



    @Test
    void shouldPreventStockLeakWhenSchedularAndUserCancelConcurrently () throws InterruptedException {

        UUID orderId = testDataSetup.createExpiredOrderWithInventory();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);


        executorService.submit( () -> {
            try {
                startLatch.await();
                orderService.cancelOrder(orderId);
            }
            catch (Exception ignored) {

            }
            finally {
                doneLatch.countDown();
            }
        });


        executorService.submit( () -> {
            try {
                startLatch.await();
                orderExpiryScheduler.cancelExpiredOrders();
            }
            catch (Exception ignored) {

            }
            finally {
                doneLatch.countDown();
            }
        });

        startLatch.countDown();
        doneLatch.await();


        Order order = orderRepository.findById(orderId).orElseThrow();
        Inventory inventory = inventoryRepository.findById(order.getProductId()).orElseThrow();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(1, inventory.getStockAvailable());

        executorService.shutdown();

    }


    @Test
    void shouldPreventStockLeakWhenSchedularCancelAndUserConfirmsConcurrently () throws InterruptedException {

        UUID orderId = testDataSetup.createExpiredOrderWithInventory();

        ExecutorService executorService = Executors.newFixedThreadPool(2);

        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);

        executorService.submit( () -> {

            try {
                startLatch.await();
                orderService.confirmOrder(orderId);
            }
            catch (Exception ignored) {

            }
            finally {
                doneLatch.countDown();
            }

        });


        executorService.submit( () -> {

            try {
                startLatch.await();
                orderExpiryScheduler.cancelExpiredOrders();
            }
            catch (Exception ignored) {

            }
            finally {
                doneLatch.countDown();
            }

        });

        startLatch.countDown();
        doneLatch.await();

        Order order = orderRepository.findById(orderId).orElseThrow();
        Inventory inventory = inventoryRepository.findById(order.getProductId()).orElseThrow();


       if (order.getStatus() == OrderStatus.CANCELLED) {
           assertEquals(1, inventory.getStockAvailable());
       }

       if (order.getStatus() == OrderStatus.CONFIRMED) {
           assertEquals(0, inventory.getStockAvailable());
       }

       executorService.shutdown();

    }




}
