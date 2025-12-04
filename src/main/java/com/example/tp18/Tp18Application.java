package com.example.tp18;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Tp18Application {
	public static void main(String[] args) {
		SpringApplication.run(Tp18Application.class, args);
		System.out.println("\n=== gRPC Server running on port 9090 ===");
		System.out.println("Use BloomRPC → localhost:9090\n");
	}
} // Saad Chihab