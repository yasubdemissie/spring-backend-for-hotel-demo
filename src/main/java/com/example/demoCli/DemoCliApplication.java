package com.example.demoCli;

import org.springframework.boot.SpringApplication;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@RestController
@SpringBootApplication
public class DemoCliApplication {

	@RequestMapping("/")
	String home() {
		return "Hello World!";
	}

	@RequestMapping("/greet")
	String greet() {
		return "Hello from Spring Boot CLI!";
	}

	@RequestMapping("/fail")
	String error() {
		return "An error occurred!";
	}

	public static void main(String[] args) {
		SpringApplication.run(DemoCliApplication.class, args);
	}

}
