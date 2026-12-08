package com.FACTor.Health_X.AI_Companion;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class AiCompanionApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiCompanionApplication.class, args);
	}

}
