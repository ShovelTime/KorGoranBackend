package com.screen.queue;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import java.io.IOException;
import java.util.Optional;


@RequestMapping("/screen")
@Configuration
@EnableWebSocket
@Controller
public class ScreenManager implements WebSocketConfigurer {

    @Autowired
    private PictureRepository pictureRepository;


    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(new QueueWebsocketHandler(), "/ws-swapper").addInterceptors();

    }


    @GetMapping("/{checkpointID}/{screenID}")
    public String serveImage(@PathVariable int CheckpointID ,@PathVariable int screenId)
    {
        return "screen-template";
    }
    @GetMapping("/user/{userID}")
    public ResponseEntity<Resource> getImageOfUser(@PathVariable String userID)
    {
        Example<DBPicture> matcher = Example.of(new DBPicture(userID), ExampleMatcher.matchingAny());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, result.getImageType()).body(new ByteArrayResource(result.getImageData()));


    }
    @GetMapping("/runner/{runnerID}")
    public ResponseEntity<Resource> getImageOfRunner(@PathVariable int runnerID)
    {

        Example<DBPicture> matcher = Example.of(new DBPicture(runnerID), ExampleMatcher.matchingAny());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, result.getImageType()).body(new ByteArrayResource(result.getImageData()));
    }
    @GetMapping("/")
    public String serveImage()
    {
        return "upload";
    }

    @PostMapping(value = "/uploadImage")
    public @ResponseBody void uploadImage(@RequestParam String userID, @RequestParam int runnerID, @RequestParam MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(runnerID, userID, image.getBytes(), image.getContentType());
        pictureRepository.save(picture);

    }
    @PostMapping(value = "/uploadImage", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public @ResponseBody void uploadImage(@RequestPart String userID, @RequestPart String runnerID, @RequestPart MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, image.getBytes(), image.getContentType());
        pictureRepository.save(picture);

    }
}
