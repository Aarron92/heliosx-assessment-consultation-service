package com.aarronevans.heliosx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

// TODO: Note that this configuration is being excluded because there's no real datasource in this program, it's being
//  mocked with a JSON file. Normally, I would just have @SpringBootApplication without the params
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class HeliosxApplication {

	public static void main(String[] args) {
		SpringApplication.run(HeliosxApplication.class, args);
	}

}
