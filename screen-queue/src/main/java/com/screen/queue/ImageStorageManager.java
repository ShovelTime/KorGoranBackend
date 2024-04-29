package com.screen.queue;


import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/image")
@RestController
public class ImageStorageManager {

    @PostMapping("/")
    public void uploadImage()
    {

    }
}
