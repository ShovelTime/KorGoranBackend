package com.screen.queue;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;


@RequestMapping("/screen")
@Controller
public class ScreenManager {

    @GetMapping("/{screenId}")
    public String serveImage(@PathVariable String screenId)
    {
        return "screen-template";
    }
}
