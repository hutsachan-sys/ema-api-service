package com.ema.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EmaApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(EmaApiApplication.class, args);
	}

}
