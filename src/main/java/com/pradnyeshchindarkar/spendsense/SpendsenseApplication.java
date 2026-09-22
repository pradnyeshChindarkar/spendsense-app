package com.pradnyeshchindarkar.spendsense;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling 
@SpringBootApplication
public class SpendsenseApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpendsenseApplication.class, args);
	}
}
