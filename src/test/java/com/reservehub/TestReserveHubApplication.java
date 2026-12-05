package com.reservehub;

import org.springframework.boot.SpringApplication;

public class TestReserveHubApplication {

	public static void main(String[] args) {
		SpringApplication.from(ReserveHubApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
