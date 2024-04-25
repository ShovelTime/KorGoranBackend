package com.camera.manage;


import org.springframework.core.io.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;


@SpringBootApplication
@Controller
@RequestMapping("/")
public class CameraApplication extends SpringBootServletInitializer {

    private static File img = null;
    public static void main(String[] args) {
        SpringApplication.run(CameraApplication.class, args);
    }

    @GetMapping(value = "/image/stored", produces = "image/*")
    public  ResponseEntity<Resource> getImage(HttpServletResponse response) throws IOException {

        if(img == null)
        {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return null;
        }
        else
        {
            FileSystemResource file = new FileSystemResource(img);
		     return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
		    "attachment; filename=\"" + file.getFilename() + "\"").body(file);
        }
    }

    @GetMapping(value="/image")
    public String displayUploadForm(Model model)
    {


        return "upload";
    }

    @PostMapping(value = "/image", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public @ResponseBody void postImage(@RequestPart MultipartFile filename) throws IOException//, @RequestHeader("Content-Type") String type)
    {

        if(img != null)
        {
            img.delete();
            img = null;
        }
        File newfile = new File("./" + filename.getOriginalFilename());
        if(!newfile.exists()) newfile.createNewFile();
        //filename.transferTo exists, but it doesnt fukken work so we are doing it ourselves instead;
        FileOutputStream toFile = new FileOutputStream(newfile);
        toFile.write(filename.getBytes());
        img = newfile;

    }

    @PostMapping(value = "/image", consumes = "image/*")
    public @ResponseBody void postImage(@RequestBody byte[] imgBinary, @RequestParam("Content-Type") String type, @RequestParam("filename") String filename) throws IOException//, @RequestHeader("Content-Type") String type)
    {

        if(img != null)
        {
            img.delete();
            img = null;
        }
        File newfile = new File("./" + filename);
        if(!newfile.exists()) newfile.createNewFile();
        //filename.transferTo exists, but it doesnt fukken work so we are doing it ourselves instead;
        FileOutputStream toFile = new FileOutputStream(newfile);
        toFile.write(imgBinary);
        img = newfile;

    }


}