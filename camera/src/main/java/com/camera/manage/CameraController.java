package com.camera.manage;


import com.fasterxml.jackson.databind.ser.Serializers;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.core.io.FileSystemResource;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.ui.Model;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import se.korgoran.helper.UserRepository;

import java.io.*;
import java.util.Base64;
import java.util.Map;

@Controller
@RequestMapping("/camera")
@Configuration
@EnableJpaRepositories(basePackages = "se.korgoran.helper")
@EntityScan(basePackages = {"se.korgoran.helper", "com.camera.manage"})
public class CameraController {


    private static File img;
    @Autowired
    private UserRepository userRepository;

    public static final int MAX_IMAGE_SIZE_BYTES = 16777215;

    @Autowired
    private Environment env;


    @GetMapping(value = "/image/stored", produces = "image/*")
    public ResponseEntity<Resource> getImage(HttpServletResponse response) throws IOException {

        if (img == null) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            return null;
        } else {
            FileSystemResource file = new FileSystemResource(img);
            return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + file.getFilename() + "\"").body(file);
        }
    }

    @GetMapping(value = "/image")
    public String displayUploadForm(Model model) {


        return "upload";
    }

    //@DeleteMapping(/image)

    @PostMapping(value = "/image", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public @ResponseBody void postImage(@RequestPart MultipartFile filename) throws IOException//, @RequestHeader("Content-Type") String type)
    {

        if (img != null) {
            img.delete();
            img = null;
        }
        File newfile = new File("./" + filename.getOriginalFilename());
        if (!newfile.exists()) newfile.createNewFile();
        //filename.transferTo exists, but it doesnt fukken work so we are doing it ourselves instead;
        FileOutputStream toFile = new FileOutputStream(newfile);
        toFile.write(filename.getBytes());
        img = newfile;

    }

    @PostMapping(value = "/image", consumes = "image/*")
    public @ResponseBody void postImage(HttpServletResponse response,
                                        @RequestBody String imgString,
                                        @RequestHeader("Content-Type") String type,
                                        //@RequestParam("filename") String filename,
                                        @RequestHeader("runnerID") Integer runnerID,
                                        @RequestHeader("Authorization") String token,
                                        @RequestHeader("userID") String userID) throws IOException//, @RequestHeader("Content-Type") String type)
    {

        if (!token.equals(env.getProperty("AUTH_KEY"))) {
            response.sendError(403, "User must be authenticated first!");
            return;
        }

        if (Base64.getDecoder().decode(imgString).length > MAX_IMAGE_SIZE_BYTES) {
            response.sendError(HttpStatus.PAYLOAD_TOO_LARGE.value());
            return;
        }

        /*
        HttpStatusCode result = sendImage(type, imgString, userID, runnerID);
        if (!result.is2xxSuccessful())
        {
            response.sendError(HttpStatus.BAD_REQUEST.value());
        }
        else
        {
            response.setStatus(result.value());
        }
        */
    }


    public String verifyUser(String userID) throws InvalidObjectException {
        var user = userRepository.findById(userID);
        return user.isPresent() ? user.get().getUserId() : null;
        /*
        RestClient defaultClient = RestClient.builder()
                .defaultHeader("Authorization", env.getProperty("AUTH_KEY"))
                .build();

        RestClient.RequestHeadersUriSpec spec = defaultClient.get();
        spec.uri("http://localhost/db/users/{id}", userID);
        RestClient.ResponseSpec result = spec.retrieve();
        if(!result.toBodilessEntity().getStatusCode().is2xxSuccessful()) return null;
        return userID;
         */
    }

    private HttpStatusCode sendImage(String contentType, String image, String userID, Integer runnerID) {
        RestClient defaultClient = RestClient.builder()
                .defaultHeader("Authorization", env.getProperty("AUTH_KEY"))
                .build();
        ResponseEntity<Void> response = defaultClient.post().uri("http://localhost:8082/screen/uploadImage").body(Map.of(
                "contentType", contentType,
                "image", image,
                "userID", userID,
                "runnerID", runnerID.toString())).retrieve().toBodilessEntity();

        return response.getStatusCode();


    }

}