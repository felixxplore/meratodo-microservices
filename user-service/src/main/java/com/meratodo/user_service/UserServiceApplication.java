package com.meratodo.user_service;

import com.meratodo.user_service.service.UserGrpcService;
import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

import java.io.IOException;

@SpringBootApplication
@EnableDiscoveryClient
public class UserServiceApplication {

	private Server grpcServer;

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}
	@PostConstruct
	public void startGrpcServer() throws IOException {
		grpcServer = ServerBuilder.forPort(50091)
				.addService((BindableService) new UserGrpcService())
				.build()
				.start();
	}

	@PreDestroy
	public void stopGrpcServer() {
		if (grpcServer != null) {
			grpcServer.shutdown();
		}
	}
}
