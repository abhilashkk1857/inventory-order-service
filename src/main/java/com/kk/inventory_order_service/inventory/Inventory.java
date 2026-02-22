package com.kk.inventory_order_service.inventory;

import com.kk.inventory_order_service.product.Product;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "stock_available", nullable = false)
    private Integer stockAvailable;


    @OneToOne(optional = false)
    @MapsId
    @JoinColumn(name = "product_id")
    private Product product;


}
