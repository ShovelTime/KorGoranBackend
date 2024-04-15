package com.server.example;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class MainController {

    @GetMapping("/")
    public String viewIndex(Model addModel) {
        addModel.addAttribute("header", "Maven Gen War");
        return "index";

    }

}
