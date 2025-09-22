package com.example.demos2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class Demos2Application {

	public static void main(String[] args) {
		SpringApplication.run(Demos2Application.class, args);
	}

}

