package se.korgoran.screen.queue;


import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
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
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.PerConnectionWebSocketHandler;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.util.*;


@RequestMapping("/screen")
@Configuration
@EnableWebSocket
@Controller
public class ScreenManager implements WebSocketConfigurer {

    @Autowired
    private PictureRepository pictureRepository;
    private RestTemplate restTemplate;

    @Autowired
    private Environment env;
    private DBPicture latestPicture;
    private ArrayList<ScreenQueueWebsocketHandler> screenConnections = new ArrayList<>();
    private HashMap<Integer, List<ScreenQueueWebsocketHandler>> screenCheckpointConnection = new HashMap<>();
    private HashMap<Integer, List<String>> trackedRunners;

    @PostMapping("/receiveData")
    public String receiveData(@RequestPart Integer runnerID, @RequestPart Integer checkpointID) {
        // if trackedRunners.contains(runner)


        return "Data recieved";
    }


//    @PostMapping("/displayImage/")
//    public @ResponseBody String receiveData(@RequestParam Integer runnerID, @RequestParam Integer checkpointID) throws IOException {
//        // if trackedRunners.contains(runner)
//        // if runner hasn'nt been shown an image
//
//        System.out.println("Received runnerID: " + runnerID + ", checkpointID: " + checkpointID);
//
//        // Get the first image associated with the runner
//        Example<DBPicture> matcher = Example.of(new DBPicture(runnerID), ExampleMatcher.matchingAny());
//        List<DBPicture> results = pictureRepository.findAll(matcher);
//        DBPicture result = results.get(0);
//
//        screenCheckpointConnection.get(checkpointID -1).get(0).send(result);
//
//        return "Data recieved";
//    }

    @PostMapping(value = "/mock", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @ResponseBody
    public void displayImage(@RequestPart String runnerID, @RequestPart String checkpointID) throws IOException {

        // Get the first image associated with the runner
        Example<DBPicture> matcher = Example.of(new DBPicture(Integer.parseInt(runnerID)), ExampleMatcher.matchingAny());
        List<DBPicture> results = pictureRepository.findAll(matcher);
        DBPicture result = results.get(0);

         screenCheckpointConnection.get(Integer.parseInt(checkpointID)).get(0).send(result);
    }

    @GetMapping("/mock")
    public String mock() {
        return "mock-runner";
    }

    @EventListener

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        PerConnectionWebSocketHandler beanSocket = new PerConnectionWebSocketHandler(ScreenQueueWebsocketHandler.class);
        beanSocket.setBeanFactory(new ScreenQueueWebsocketHandlerAutowiredBeanFactory(this));
        registry.addHandler(beanSocket, "/ws-swapper");

    }

    public DBPicture getLatestPicture() {
        if (latestPicture == null) {
            latestPicture = this.getImageFromDatabase(new DBPicture(4));
        }
        return latestPicture;
    }

    public int registerScreenConnection(ScreenQueueWebsocketHandler conn, int checkpointNumber) {
        if (!screenConnections.contains(conn)) {
            List<ScreenQueueWebsocketHandler> connections = screenCheckpointConnection.getOrDefault(checkpointNumber, new ArrayList<>());
            connections.add(conn);
            screenCheckpointConnection.putIfAbsent(checkpointNumber, connections);
            screenConnections.add(conn);
        }
        return screenConnections.indexOf(conn);
    }

    public void swapCheckpointRegistration(ScreenQueueWebsocketHandler conn, int oldCheckpoint, int newCheckpoint) {
        List<ScreenQueueWebsocketHandler> list = screenCheckpointConnection.get(oldCheckpoint);
        if (list == null) throw new NoSuchElementException();
        list.remove(conn);
        List<ScreenQueueWebsocketHandler> newList = screenCheckpointConnection.getOrDefault(newCheckpoint, new ArrayList<>());
        newList.add(conn);
        screenCheckpointConnection.putIfAbsent(newCheckpoint, newList);

    }

    @NonNull
    public void removeScreen(ScreenQueueWebsocketHandler conn, int checkpoint) {
        screenConnections.remove(conn);
        List<ScreenQueueWebsocketHandler> list = screenCheckpointConnection.getOrDefault(checkpoint, new ArrayList<>());
        list.remove(conn);
    }


    @GetMapping("/{checkpointID}")
    public String serveImage(HttpServletResponse response, @PathVariable int checkpointID, Model model) throws IOException {
        if (checkpointID < 0) {
            response.sendError(HttpStatus.BAD_REQUEST.value(), "Checkpoint ID cannot be negative!");
            return null;
        }
        model.addAttribute("checkpoint", checkpointID);
        return "screen-template";
    }

    @GetMapping("/images/{userID}")
    public ResponseEntity<Resource> getImageOfUser(@PathVariable String userID) {
        Example<DBPicture> matcher = Example.of(new DBPicture(userID), ExampleMatcher.matchingAny());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, result.getImageType()).body(new ByteArrayResource(result.getImageData()));


    }

    @GetMapping("/images/{runnerID}")
    public ResponseEntity<Resource> getImageOfRunner(HttpServletResponse response, @PathVariable int runnerID, @RequestHeader("Token") String token) throws IOException {

        if(!verifyUser(token))
        {
            response.sendError(404);
            return null;
        }
        Example<DBPicture> matcher = Example.of(new DBPicture(runnerID), ExampleMatcher.matchingAny());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, result.getImageType()).body(new ByteArrayResource(result.getImageData()));
    }


    public DBPicture getImageFromDatabase(DBPicture matcherPattern) {
        Example<DBPicture> matcher = Example.of(matcherPattern, ExampleMatcher.matchingAny());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();
        return result;
    }


    @GetMapping("/")
    public String serveImage() {
        return "upload";
    }



    @PostMapping(value = "/uploadImage")
    public @ResponseBody void uploadImage(HttpServletResponse response,
                                          @RequestBody Map<String, String> body, @RequestHeader("Authorization") String pass) throws IOException {

        if (!pass.equals(env.getProperty("AUTH_KEY"))) {
            response.sendError(404);
            return;
        }
        String type = body.get("contentType");
        String image = body.get("image");
        String runnerID = body.get("runnerID");
        String userID = body.get("userID");
        if (runnerID == null || userID == null || type == null || image == null) {
            response.sendError(HttpStatus.BAD_REQUEST.value());
            return;
        }
        DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, Base64.getDecoder().decode(image), type);
        pictureRepository.save(picture);
        runnerTrackerAddTrack(Integer.parseInt(runnerID), userID);


    }

    private HttpStatus runnerTrackerAddTrack(Integer runnerID, String userID) {
        if(trackedRunners.containsKey(runnerID)) return HttpStatus.ACCEPTED;
        List<String> list = new ArrayList<>();
        list.add(userID);
        trackedRunners.put(runnerID, list);
        RestClient client = RestClient.builder().defaultHeader("Authorization", env.getProperty("AUTH_KEY")).build();
        client.get().uri("https://localhost/track/pretrack");
return null;
    }


    @PostMapping(value = "/uploadImage", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public @ResponseBody void uploadImage(@RequestPart String userID, @RequestPart String runnerID, @RequestPart MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, image.getBytes(), image.getContentType());
        pictureRepository.save(picture);
        latestPicture = picture;
    }

    private boolean verifyUser(String userToken) throws InvalidObjectException {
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
}
