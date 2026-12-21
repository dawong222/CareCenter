package io.github.dawong222.carecenter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class CarecenterApplication {

	public static void main(String[] args) {
		SpringApplication.run(CarecenterApplication.class, args);
	}

}
