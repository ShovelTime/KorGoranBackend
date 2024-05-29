package se.korgoran.screen.queue;


import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.*;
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
import se.korgoran.helper.DBPicture;
import se.korgoran.helper.PictureRepository;
import se.korgoran.helper.UserRepository;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.util.*;

@EnableJpaRepositories(basePackages = "se.korgoran.helper")
@EntityScan(basePackages = "se.korgoran.helper")
@RequestMapping("/screen")
@Configuration
@EnableWebSocket
@Controller
public class ScreenManager implements WebSocketConfigurer {

    @Autowired
    private PictureRepository pictureRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Environment env;
    private DBPicture latestPicture;
    private ArrayList<ScreenQueueWebsocketHandler> screenConnections = new ArrayList<>();
    private HashMap<Integer, List<ScreenQueueWebsocketHandler>> screenCheckpointConnection = new HashMap<>();
    private HashMap<Integer, HashSet<String>> trackedRunners = new HashMap<>();

    @Autowired
    private RestTemplate restTemplate;

    @PostMapping(value = "/mock", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    @ResponseBody
    public String displayImage(@RequestPart String runnerID, @RequestPart String checkpointID) throws IOException {
        // Get the first image associated with the runner
        List<DBPicture> results;
        try {
            Example<DBPicture> matcher = Example.of(new DBPicture(Integer.parseInt(runnerID)), ExampleMatcher.matchingAny());
            results = pictureRepository.findAll(matcher);
        }
        catch(Exception e)
        {
            return e.getMessage();
        }
        if(results == null || results.isEmpty()) {
            return "No images found with this associated runner!";
        }
        DBPicture image = results.get(0);
        if(screenCheckpointConnection.containsKey(Integer.parseInt(checkpointID)))
        {
            List<ScreenQueueWebsocketHandler> list = screenCheckpointConnection.get(Integer.parseInt(checkpointID));
            if(list == null || list.isEmpty())
            {
                return "No screens currently connected at selected checkpoint!";
            }
            list.get(0).send(image);
            new Notification(runnerID).send();
        }
        else {
            return "Checkpoint is currently not registered!";
        }
         // Sends image to checkpoint

        return image.getUserID();
    }

    /*
    @GetMapping("/mock")
    public String mock() {
        return "mock-runner";
    }

    */


    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        PerConnectionWebSocketHandler beanSocket = new PerConnectionWebSocketHandler(ScreenQueueWebsocketHandler.class);
        beanSocket.setBeanFactory(new ScreenQueueWebsocketHandlerAutowiredBeanFactory(this));
        registry.addHandler(beanSocket, "/ws-swapper");

    }

    public DBPicture getLatestPicture() {
        if (latestPicture == null) {
            latestPicture = this.getImageFromDatabase(new DBPicture(4)); // whatever the default staring image should be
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


    @PostMapping("/runner/{runnerId}")
    public ResponseEntity<String> triggerRunner(@RequestHeader("Authorization") String authToken, @PathVariable String runnerId) {
        if (!authToken.equals(env.getProperty("AUTH_KEY"))) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }

        JSONObject returnObject = new JSONObject();
        returnObject.put(runnerId, runnerId);
        //UserID required here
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

    @GetMapping("/images/user/{userID}")
    public ResponseEntity<String> getImageOfUser(@PathVariable String userID, @RequestHeader("Authorization") String token) {
        Example<DBPicture> matcher = Example.of(new DBPicture(userID), ExampleMatcher.matchingAll());
        List<DBPicture> result = pictureRepository.findAll(matcher);
        if(result.isEmpty())
        {
            return ResponseEntity.noContent().build();
        }
        JSONObject object = new JSONObject();
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < result.size(); i++) {
            DBPicture picture = result.get(i);
            jsonArray.put(i, Map.of(
                    "pictureID", picture.getPictureID(),
                    "runnerID", picture.getRunnerID()
            ));
        }
        object.put( "result",jsonArray);

        return ResponseEntity.ok(object.toString());

    }

    @GetMapping("/images/runner/{runnerID}")
    public @ResponseBody ResponseEntity<String> getRunnerImageList(HttpServletResponse response, @PathVariable int runnerID, @RequestHeader String userID, @RequestHeader("Authorization") String token) throws IOException {
        if (!token.equals(env.getProperty("AUTH_KEY"))) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        String res = verifyUser(userID);
        if (res == null) {
            return ResponseEntity.notFound().build();
        }

        Example<DBPicture> matcher = Example.of(new DBPicture(runnerID, userID), ExampleMatcher.matchingAll());
        List<DBPicture> result = pictureRepository.findAll(matcher);
        if(result.isEmpty())
        {
            return ResponseEntity.noContent().build();
        }
        long[] pictureIDs = new long[result.size()];
        for (int i = 0; i < result.size(); i++) {
            DBPicture picture = result.get(i);
            pictureIDs[i] = picture.getPictureID();
        }
        JSONObject returnObject = new JSONObject();
        returnObject.put("ids", pictureIDs);
        return ResponseEntity.ok(returnObject.toString());

    }

    @GetMapping("/images/id/{pictureId}")
    public @ResponseBody ResponseEntity<Resource> getPicture(@PathVariable long pictureId, @RequestHeader String userID, @RequestHeader("Authorization") String token) throws IOException {
        if (!token.equals(env.getProperty("AUTH_KEY"))) {
            return new ResponseEntity<>(HttpStatus.FORBIDDEN);
        }
        String res = verifyUser(userID);
        if (res == null) {
            return ResponseEntity.notFound().build();
        }

        Example<DBPicture> matcher = Example.of(new DBPicture(pictureId, userID), ExampleMatcher.matchingAll());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, result.getImageType())
                .header("runnerID", result.getRunnerID().toString())
                .body(new ByteArrayResource(result.getImageData()));
    }

    @DeleteMapping("/images/id/{pictureId}")
    public ResponseEntity<Void> deleteImage(@PathVariable long pictureId, @RequestHeader String userID, @RequestHeader("Authorization") String token) throws IOException {
        if (!token.equals(env.getProperty("AUTH_KEY"))) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        String res = verifyUser(userID);
        if (res == null) {
            return ResponseEntity.notFound().build();
        }
        Example<DBPicture> matcher = Example.of(new DBPicture(pictureId, userID), ExampleMatcher.matchingAll());
        Optional<DBPicture> result = pictureRepository.findOne(matcher);
        if(!result.isPresent())
        {
            return ResponseEntity.noContent().build();
        }
        DBPicture picture = result.get();
        pictureRepository.delete(picture);
        return ResponseEntity.ok().build();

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
    public ResponseEntity<String> uploadImage(@RequestBody Map<String, String> body, @RequestHeader("Authorization") String pass) throws IOException {

        if (!pass.equals(env.getProperty("AUTH_KEY"))) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        String type = body.get("contentType");
        String image = body.get("image");
        String runnerID = body.get("runnerID");
        String userID = body.get("userID");
        if (runnerID == null || userID == null || type == null || image == null) {
            return ResponseEntity.badRequest().body(body.toString());
        }
        try {
            var res = runnerTrackerAddTrack(Integer.parseInt(runnerID), userID);
            if (!res.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(res.getStatusCode()).body(res.getBody());
            }
            DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, Base64.getDecoder().decode(image), type);
            pictureRepository.save(picture);
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
        return ResponseEntity.ok().build();

    }

    private ResponseEntity<String> runnerTrackerAddTrack(Integer runnerID, String userID) {
        RestClient client = RestClient.builder().defaultHeader("Authorization", env.getProperty("AUTH_KEY")).build();
        RestClient.ResponseSpec response = client.post().uri("http://localhost:8080/tracking/track/pretrack")
                .header("userID", userID)
                .header("runnerID", runnerID.toString())
                .retrieve();
        if(!response.toBodilessEntity().getStatusCode().is2xxSuccessful())
        {
            ResponseEntity<String> entity = response.toEntity(String.class);
            if(entity.hasBody())
            {
                return ResponseEntity.status(entity.getStatusCode()).body(entity.getBody());
            }
            else
            {
                return ResponseEntity.status(entity.getStatusCode()).build();
            }
        }
        if (trackedRunners.containsKey(runnerID)) {
            if(!trackedRunners.get(runnerID).contains(userID)) {
                trackedRunners.get(runnerID).add(userID);
            }
            return ResponseEntity.accepted().build();
        }
        trackedRunners.put(runnerID, new HashSet<>(List.of(userID)));


        return ResponseEntity.status(response.toBodilessEntity().getStatusCode()).build();
    }


    @PostMapping(value = "/uploadImage", consumes = {MediaType.MULTIPART_FORM_DATA_VALUE})
    public @ResponseBody void uploadImage(@RequestPart String userID, @RequestPart String runnerID, @RequestPart MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, image.getBytes(), image.getContentType());
        pictureRepository.save(picture);
        latestPicture = picture;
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
}
