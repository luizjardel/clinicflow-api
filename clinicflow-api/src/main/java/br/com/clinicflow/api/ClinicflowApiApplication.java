package br.com.clinicflow.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ClinicflowApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClinicflowApiApplication.class, args);
	}

}
