package com.vis.Nio_Core_ChatServer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NioCoreChatServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(NioCoreChatServerApplication.class, args);
        System.out.println("Nio server Engine Start- server ");
	}

}
