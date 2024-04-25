package com.server.example.echo;

import org.springframework.web.bind.annotation.*;

@RequestMapping("/")
@RestController
public class EchoController {

    private int counter = 0;

    @PostMapping("/")
    public String post(@RequestBody String body) {
        counter++;
        return counter + ", " + body;
    }

    // Not idempotent for testing purposes
    @GetMapping("/")
    public int get() {
        return counter++;
    }
}