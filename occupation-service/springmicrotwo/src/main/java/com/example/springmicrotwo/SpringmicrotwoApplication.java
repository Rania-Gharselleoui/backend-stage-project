package com.example.springmicrotwo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients // important
public class SpringmicrotwoApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringmicrotwoApplication.class, args);
	}

}
