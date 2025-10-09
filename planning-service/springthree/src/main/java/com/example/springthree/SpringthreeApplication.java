package com.example.springthree;

import com.example.springthree.Service.GeminiPlanningService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.ConfigurableApplicationContext;

@EnableFeignClients(basePackages = "com.example.springthree")
@SpringBootApplication
public class SpringthreeApplication {
	public static void main(String[] args) {
		SpringApplication.run(SpringthreeApplication.class, args); }
}
