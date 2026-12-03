package com.ahmetarslan.blastserver;

import org.springframework.boot.SpringApplication;

public class TestBlastServerApplication {

	public static void main(String[] args) {
		SpringApplication.from(BlastServerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
