package com.Scalable.E_Commerce.Platform.User.Service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@EnableFeignClients
@EnableDiscoveryClient
public class UserServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserServiceApplication.class, args);
	}

/*	For communicate with microservices using Rest template Technic
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}*/


//Communicate using webclient
//	@Bean
//	public WebClient webClient() {
//		return WebClient.builder().build();
//	}

}
