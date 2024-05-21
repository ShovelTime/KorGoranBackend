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

import java.io.*;
import java.util.Base64;
import java.util.Map;


@SpringBootApplication
@Controller
@RequestMapping("/camera")
public class CameraApplication extends SpringBootServletInitializer {


    private static File img;

    public static final int MAX_IMAGE_SIZE_BYTES = 16777215;
    @Autowired
    private Environment env;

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
    public @ResponseBody void postImage(HttpServletResponse response,
                                        @RequestBody String imgBinary,
                                        @RequestParam("Content-Type") String type,
                                        //@RequestParam("filename") String filename,
                                        @RequestHeader("Token") String userToken,
                                        @RequestHeader("runnerID") Integer runnerID,
                                        @RequestHeader("userID") String userID) throws IOException//, @RequestHeader("Content-Type") String type)
    {

        if(!verifyUser(userToken, userID))
        {
            response.sendError(403, "User must be authenticated first!");
            return;
        }

        if(Base64.getDecoder().decode(imgBinary).length < MAX_IMAGE_SIZE_BYTES)
        {
            response.sendError(HttpStatus.PAYLOAD_TOO_LARGE.value());
            return;
        }

        HttpStatus result = sendImage(type, imgBinary, userID, runnerID).is2xxSuccessful()
        if (result.is2xxSuccessful())
        {
            response.sendError(HttpStatus.BAD_REQUEST.value());
        }
        else
        {
            response.setStatus(result.value());
        }
    }


    private boolean verifyUser(String userToken, String userID) throws InvalidObjectException {
        RestClient defaultClient = RestClient.builder()
                .defaultHeader("Authorization", env.getProperty("AUTH_KEY"))
                .build();

        RestClient.RequestHeadersUriSpec spec = defaultClient.get();
        spec.uri("https://localhost/auth/user/{jwt}", userToken);
        String result = spec.retrieve().body(String.class);
        JSONObject valid = new JSONObject(result);
        if(!valid.has("isValid")) throw new InvalidObjectException("JSON Format Invalid!");
        return valid.getBoolean("isValid");
    }

    private HttpStatusCode sendImage(String contentType ,String image, String userID, Integer runnerID)
    {
        RestClient defaultClient = RestClient.builder()
                .defaultHeader("Authorization", env.getProperty("AUTH_KEY"))
                .build();
        ResponseEntity<Void> response = defaultClient.post().uri("https://localhost/screen/uploadImage").body(Map.of(
                "contentType", contentType,
                "image", image,
                "userID", userID,
                "runnerID", runnerID.toString())).retrieve().toBodilessEntity();

        return response.getStatusCode();






    }

}