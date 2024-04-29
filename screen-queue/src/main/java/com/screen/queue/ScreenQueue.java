package com.screen.queue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;


@RequestMapping("/")
@SpringBootApplication
public class ScreenQueue extends SpringBootServletInitializer {
    public static void main(String[] args) {
        SpringApplication.run(ScreenQueue.class, args);
    }

}