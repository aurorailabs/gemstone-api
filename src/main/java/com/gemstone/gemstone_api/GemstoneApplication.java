package com.gemstone.gemstone_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GemstoneApplication {

	public static void main(String[] args) {
		// Set system property to increase Tomcat file count limit (default is 1000)
		// This allows more file parts in multipart requests
		// Must be set BEFORE Spring Boot starts Tomcat
		System.setProperty("org.apache.tomcat.util.http.fileupload.FileUploadBase.fileCountMax", "10000");
		System.setProperty("org.apache.commons.fileupload.FileUploadBase.fileCountMax", "10000");
		
		SpringApplication.run(GemstoneApplication.class, args);
	}

}
