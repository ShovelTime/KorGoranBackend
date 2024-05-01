package com.screen.queue;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;


@RequestMapping("/screen")
@Controller
public class ScreenManager {

    @Autowired
    private PictureRepository pictureRepository;
    @GetMapping("/{screenId}")
    public String serveImage(@PathVariable String screenId)
    {
        return "screen-template";
    }
    @GetMapping("/")
    public String serveImage()
    {
        return "upload";
    }

    @PostMapping(value = "/upload")
    public void uploadImage(@RequestParam String userID, @RequestParam int runnerID, @RequestParam MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(runnerID, userID, image);
        pictureRepository.save(picture);

    }
    @PostMapping(value = "/upload", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public void uploadImage(@RequestPart String userID, @RequestPart String runnerID, @RequestPart MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, image);
        pictureRepository.save(picture);

    }
}
