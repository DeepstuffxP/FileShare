package com.aesop.filesharing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class FilesharingApplication {
	public static void main(String[] args) {
		SpringApplication.run(FilesharingApplication.class, args);
	}

}
