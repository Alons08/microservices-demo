package com.alocode.orden_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
@EnableJpaRepositories("com.alocode.orden_service.repository")
@EntityScan("com.alocode.orden_service.model")
public class OrdenServiceApplication {
	public static void main(String[] args) {
		SpringApplication.run(OrdenServiceApplication.class, args);
	}
}