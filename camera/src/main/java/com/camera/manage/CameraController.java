package com.camera.manage;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;



@RestController
@RequestMapping("/")
public class CameraController {

    private static File img;

    @GetMapping(value = "/image/stored", produces = "image/*")
    public ResponseEntity<Resource> getImage(HttpServletResponse response) throws IOException {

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
    public @ResponseBody void postImage(@RequestBody byte[] imgBinary, @RequestHeader("Content-Type") String type, @RequestHeader("filename") String filename) throws IOException//, @RequestHeader("Content-Type") String type)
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
