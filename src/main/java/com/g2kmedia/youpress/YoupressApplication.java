package com.g2kmedia.youpress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class YoupressApplication {

	public static void main(String[] args) {
		SpringApplication.run(YoupressApplication.class, args);
	}

}