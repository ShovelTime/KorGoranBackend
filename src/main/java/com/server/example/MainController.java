package com.server.example;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/")
public class MainController {

    @GetMapping("/")
    public String viewIndex(Model addModel) {
        addModel.addAttribute("header", "Maven Gen War");
        File file = new File(getClass().getResource("index.html").getFile());
        try
        {
            return Files.readString(Path.of(file.getPath()));
        }
        catch(Exception e)
        {
            return "Load failed";
        }

    }

}
