package com.screen.queue;


import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.ResolvableType;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.PerConnectionWebSocketHandler;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;


@RequestMapping("/screen")
@Configuration
@EnableWebSocket
@Controller
public class ScreenManager implements WebSocketConfigurer {

    @Autowired
    private PictureRepository pictureRepository;
    private DBPicture latestPicture;
    private ArrayList<ScreenQueueWebsocketHandler> screenConnections = new ArrayList<>();
    private HashMap<Integer, List<ScreenQueueWebsocketHandler>> screenCheckpointConnection = new HashMap<>();


    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        PerConnectionWebSocketHandler beanSocket = new PerConnectionWebSocketHandler(ScreenQueueWebsocketHandler.class);
        beanSocket.setBeanFactory(new ScreenQueueWebsocketHandlerAutowiredBeanFactory(this));
        registry.addHandler(beanSocket, "/ws-swapper");

    }

    public DBPicture getLatestPicture()
    {
        if(latestPicture == null)
        {
            latestPicture = this.getImageFromDatabase(new DBPicture(67));
        }
        return latestPicture;
    }

    public int registerScreenConnection(ScreenQueueWebsocketHandler conn, int checkpointNumber)
    {
        if(!screenConnections.contains(conn))
        {
            List<ScreenQueueWebsocketHandler> connections = screenCheckpointConnection.getOrDefault(checkpointNumber, new ArrayList<>());
            connections.add(conn);
            screenCheckpointConnection.putIfAbsent(checkpointNumber, connections);
            screenConnections.add(conn);
        }
        return screenConnections.indexOf(conn);
    }

    public void swapCheckpointRegistration(ScreenQueueWebsocketHandler conn, int oldCheckpoint, int newCheckpoint)
    {
        List<ScreenQueueWebsocketHandler> list = screenCheckpointConnection.get(oldCheckpoint);
        if(list == null) throw new NoSuchElementException();
        list.remove(conn);
        List<ScreenQueueWebsocketHandler> newList = screenCheckpointConnection.getOrDefault(newCheckpoint, new ArrayList<>());
        newList.add(conn);
        screenCheckpointConnection.putIfAbsent(newCheckpoint, newList);

    }

    @NonNull
    public void removeScreen(ScreenQueueWebsocketHandler conn, int checkpoint)
    {
        screenConnections.remove(conn);
        List<ScreenQueueWebsocketHandler> list = screenCheckpointConnection.getOrDefault(checkpoint, new ArrayList<>());
        list.remove(conn);
    }


    @GetMapping("/{checkpointID}")
    public String serveImage(HttpServletResponse response, @PathVariable int checkpointID, Model model) throws IOException {
        if(checkpointID < 0)
        {
            response.sendError(HttpStatus.BAD_REQUEST.value(), "Checkpoint ID cannot be negative!");
            return null;
        }
        model.addAttribute("checkpoint", checkpointID);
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

    public DBPicture getImageFromDatabase(DBPicture matcherPattern)
    {
        Example<DBPicture> matcher = Example.of(matcherPattern, ExampleMatcher.matchingAny());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();
        return result;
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
        latestPicture = picture;
        for (ScreenQueueWebsocketHandler session: screenConnections) {
            session.send(picture);

        }

    }
}
