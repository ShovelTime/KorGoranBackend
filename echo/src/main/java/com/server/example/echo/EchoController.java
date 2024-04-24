package com.server.example.echo;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@RestController
public class EchoController {

    private int counter = 0;

    @PostMapping("/echo")
    public String post(@RequestBody String body) {
        counter++;
        return counter + ", " + body;
    }

    // Not idempotent for testing purposes
    @GetMapping("/echo")
    public int get() {
        return counter++;
    }
}