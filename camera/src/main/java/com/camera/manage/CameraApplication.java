package com.camera.manage;


import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


@SpringBootApplication
@Controller
@RequestMapping("/")
public class CameraApplication {

    private static MultipartFile img = null;
    public static void main(String[] args) {
        System.out.println("Hello world!");
    }

    @GetMapping(value = "/image", produces = "image/*")
    public @ResponseBody byte[] getImage(HttpServletResponse response) throws IOException {
        if(img == null || img.isEmpty())
        {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return null;
        }
        else
        {
            response.setContentType(img.getContentType());
            return img.getBytes();
        }
    }

    @PostMapping(value = "/image", consumes = "image/*")
    @RequestHeader("Content-Type") String contentType,
    public @ResponseBody

}