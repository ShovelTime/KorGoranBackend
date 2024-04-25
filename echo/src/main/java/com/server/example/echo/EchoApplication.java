package com.server.example.echo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@SpringBootApplication
public class EchoApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(EchoApplication.class, args);
    }
}
