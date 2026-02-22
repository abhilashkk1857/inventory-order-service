package com.kk.inventory_order_service.order;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderExpiryScheduler {

    private final OrderRepository orderRepository;
    private final OrderService orderService;


    @Scheduled(fixedDelay = 60_000)
    public void cancelExpiredOrders () {

        List<Order> expiredOrders = orderRepository.findByStatusAndExpiresAtBefore(OrderStatus.CREATED, LocalDateTime.now());

        for (Order expiredOrder : expiredOrders) {
            try {
                orderService.cancelOrder(expiredOrder.getOrderId());
            }
            catch (Exception exception) {
                log.error("Unable to cancel the expired Order : {} ", expiredOrder.getOrderId(), exception);
            }
        }

    }

}
