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
import org.springframework.http.*;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.socket.WebSocketHandler;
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

    @Autowired
    private Environment env;
    private DBPicture latestPicture;
    private ArrayList<ScreenQueueWebsocketHandler> screenConnections = new ArrayList<>();
    private HashMap<Integer, List<ScreenQueueWebsocketHandler>> screenCheckpointConnection = new HashMap<>();
    private HashMap<Integer, List<String>> trackedRunners;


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


    @PostMapping("/runner/{runnerId")
    public ResponseEntity<String> triggerRunner(@RequestBody String runnerId, @RequestHeader("Authorization") String authToken)
    {
        if(!authToken.equals(env.getProperty("AUTH_TOKEN")))
        {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }



        JSONObject returnObject = new JSONObject();
        returnObject.put(runnerId, runnerId);
        returnObject.put("displayed", true);
        return ResponseEntity.ok(returnObject.toString());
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
    public @ResponseBody ResponseEntity<String> getRunnerImageList(@PathVariable int runnerID, @RequestHeader("Token") String token) throws IOException {
        String userID = verifyUser(token);
        if(userID == null)
        {
            return ResponseEntity.notFound().build();
        }

        Example<DBPicture> matcher = Example.of(new DBPicture(runnerID, userID), ExampleMatcher.matchingAll());
        List<DBPicture> result = pictureRepository.findAll(matcher);
        long[] pictureIDs = new long[result.size()];
        for (int i = 0; i < result.size(); i++) {
            DBPicture picture = result.get(i);
            pictureIDs[i] = picture.getPictureID();
        }
        JSONObject returnObject = new JSONObject();
        returnObject.put("ids", pictureIDs);
        return ResponseEntity.ok(returnObject.toString());

    }

    @GetMapping("/images/id/{pictureId")
    public @ResponseBody ResponseEntity<String> getPicture(@PathVariable long pictureId, @RequestHeader("Token") String token) throws IOException {
        String userID = verifyUser(token);
        if(userID == null)
        {
            return ResponseEntity.notFound().build();
        }

        Example<DBPicture> matcher = Example.of(new DBPicture(pictureId, userID), ExampleMatcher.matchingAll());
        List<DBPicture> result = pictureRepository.findAll(matcher);
        long[] pictureIDs = new long[result.size()];
        for (int i = 0; i < result.size(); i++) {
            DBPicture picture = result.get(i);
            pictureIDs[i] = picture.getPictureID();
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

    private HttpStatusCode runnerTrackerAddTrack(Integer runnerID, String userID) {
        if(trackedRunners.containsKey(runnerID)) return HttpStatus.ACCEPTED;
        trackedRunners.put(runnerID, new ArrayList<>(List.of(userID)));
        RestClient client = RestClient.builder().defaultHeader("Authorization", env.getProperty("AUTH_KEY")).build();
        ResponseEntity<Void> response =  client.get().uri("https://localhost/track/pretrack")
                .header("userID", userID)
                .header("runnerID", runnerID.toString())
                .retrieve().toBodilessEntity();
        return response.getStatusCode();
    }


    @PostMapping(value = "/uploadImage", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public @ResponseBody void uploadImage(@RequestPart String userID, @RequestPart String runnerID, @RequestPart MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, image.getBytes(), image.getContentType());
        pictureRepository.save(picture);
        latestPicture = picture;
    }

    private String verifyUser(String userToken) throws InvalidObjectException {
        RestClient defaultClient = RestClient.builder()
                .defaultHeader("Authorization", env.getProperty("AUTH_KEY"))
                .build();

        RestClient.RequestHeadersUriSpec spec = defaultClient.get();
        spec.uri("https://localhost/auth/user/{jwt}", userToken);
        String result = spec.retrieve().body(String.class);
        JSONObject valid = new JSONObject(result);
        if(!valid.has("isValid")) throw new InvalidObjectException("JSON Format Invalid!");
        if(!valid.getBoolean("isValid")) return null;
        return valid.getString("userId");
    }
}
