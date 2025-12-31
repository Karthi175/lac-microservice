package com.Karthi175.eurekaserevr;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurekaserevrApplication {

	public static void main(String[] args) {
		SpringApplication.run(EurekaserevrApplication.class, args);
	}

}
