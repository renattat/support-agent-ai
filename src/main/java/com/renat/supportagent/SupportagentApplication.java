package com.renat.supportagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@ConfigurationProperties // to read properties using POJO object
public class SupportagentApplication {

	public static void main(String[] args) {
		SpringApplication.run(SupportagentApplication.class, args);
	}

}
