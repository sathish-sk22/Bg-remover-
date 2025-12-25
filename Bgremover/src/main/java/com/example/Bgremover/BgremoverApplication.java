package com.example.Bgremover;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class BgremoverApplication {

	public static void main(String[] args) {
		SpringApplication.run(BgremoverApplication.class, args);
	}

}
