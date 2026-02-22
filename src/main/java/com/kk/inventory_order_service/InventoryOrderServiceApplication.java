package com.kk.inventory_order_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class InventoryOrderServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryOrderServiceApplication.class, args);
	}

}
