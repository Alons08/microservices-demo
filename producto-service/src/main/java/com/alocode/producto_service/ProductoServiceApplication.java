package com.alocode.producto_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableDiscoveryClient
@EnableJpaRepositories("com.alocode.producto_service.repository")
@EntityScan("com.alocode.producto_service.model")
public class ProductoServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(ProductoServiceApplication.class, args);
	}
}