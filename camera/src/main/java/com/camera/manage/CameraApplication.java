package com.camera.manage;


import com.fasterxml.jackson.databind.ser.Serializers;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import se.korgoran.db.DatabaseApplication;

import java.io.*;
import java.util.Base64;
import java.util.Map;


@SpringBootApplication(exclude = DatabaseApplication.class)
public class CameraApplication extends SpringBootServletInitializer {

    public static void main(String[] args) {
        SpringApplication.run(CameraApplication.class, args);
    }


}