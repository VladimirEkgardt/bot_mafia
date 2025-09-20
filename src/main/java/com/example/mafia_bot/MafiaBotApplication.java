package com.example.mafia_bot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MafiaBotApplication {

	public static void main(String[] args) {
		SpringApplication.run(MafiaBotApplication.class, args);
	}

}
