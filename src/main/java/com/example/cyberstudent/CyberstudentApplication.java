package com.example.cyberstudent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class CyberstudentApplication {

	public static void main(String[] args) {
		SpringApplication.run(CyberstudentApplication.class, args);
	}

}
