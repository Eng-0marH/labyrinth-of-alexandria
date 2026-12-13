package com.alexu.cse223.labyrinth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the Spring Boot server.
 */
@SpringBootApplication
public class LabyrinthApplication {

	/**
	 * Starts the embedded web server and the Spring application context.
	 *
	 * @param args command-line arguments passed to Spring
	 */
	public static void main(String[] args) {
		SpringApplication.run(LabyrinthApplication.class, args);
	}

}
