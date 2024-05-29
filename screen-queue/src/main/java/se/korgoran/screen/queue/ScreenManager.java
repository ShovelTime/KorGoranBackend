package se.korgoran.screen.queue;


import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.connector.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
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
import se.korgoran.helper.*;

import java.io.IOException;
import java.io.InvalidObjectException;
import java.net.http.HttpClient;
import java.util.*;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

@EnableJpaRepositories(basePackages = "se.korgoran.helper")
@EntityScan(basePackages = "se.korgoran.helper")
@RequestMapping("/screen")
@Configuration
@EnableWebSocket
@Controller
public class ScreenManager implements WebSocketConfigurer {

    public static final int CHECKPOINT_COUNT = 4;

    @Autowired
    private UserFollowedRunnerRepository userFollowedRunnerRepository;
    @Autowired
    private PictureRepository pictureRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private Environment env;

    private DBPicture latestPicture;
    private final LinkedBlockingQueue<ImageDisplayReport> displayedQueue = new LinkedBlockingQueue<>();
    private final HashMap<Integer, ImageSelector> checkpointHandlers = new HashMap<>(CHECKPOINT_COUNT); //checkpointID, Connections managers
    private final HashMap<Integer, HashSet<String>> trackedRunners = new HashMap<>(); //runnerID, userID,     different from runner-tracking's list as this only tracks pictures

    @Autowired
    private RestTemplate restTemplate;

    @EventListener(ApplicationStartedEvent.class)
    public void start()
    {
        fetchFollowedRunners();
        int amountImported = getDefaultImages();
        startThreads(amountImported);
    }

    private void fetchFollowedRunners()
    {
        List<UserFollowedRunner> runners = userFollowedRunnerRepository.findAll();
        for(UserFollowedRunner runner : runners)
        {
            HashSet<String> userSet = trackedRunners.getOrDefault(runner.getRunner().getPatchNumber(), new HashSet<>());
            userSet.add(runner.getUser().getUserId());
            trackedRunners.putIfAbsent(runner.getRunner().getPatchNumber(), userSet);
        }

    }

    private int getDefaultImages()
    {
        Example<DBPicture> defaultMatcher = Example.of(new DBPicture(-1, "DEFAULT"), ExampleMatcher.matchingAll());
        List<DBPicture> images = pictureRepository.findAll(defaultMatcher);

        if(images == null || images.isEmpty())
        {
            System.out.println("No default images were found, system will not be rolling rng for sponsor images even if the variable was set.");
            return 0;
        }

        ImageSelector.setDefaultImages(images);

        System.out.println(images.size() + " Default images imported from database ");
        return images.size();

    }

    private void startThreads(int defaultImages)
    {
        //no point in rolling for sponsors if nothing got imported
        boolean sponsorRNG = defaultImages == 0 ? false : Boolean.parseBoolean(env.getProperty("RANDOM_SPONSOR"));

        Thread listenerThread = new Thread(this::listenForImageDisplays);

        for (int i = 1; i <= CHECKPOINT_COUNT; i++) {

            ImageSelector manager = new ImageSelector(displayedQueue, i, sponsorRNG);
            checkpointHandlers.put(i, manager);
            manager.start();
            System.out.println("Checkpoint Thread " + i + " started.");
        }

        listenerThread.start();
        System.out.println("Listener Thread started.");
    }

    //ONLY EXECUTE OUTSIDE OF MAIN THREAD!
    private void listenForImageDisplays()
    {
        RestClient client = RestClient.builder().defaultHeader("Authorization", env.getProperty("AUTH_KEY")).build();
        RestClient.RequestBodySpec spec = client.post().uri("http://localhost:8080/tracking/track/displayed");

        while(true)
        {
            ImageDisplayReport event;
            try {
                event = displayedQueue.take();
                // TODO: actually send event to runner-tracking.
                System.out.println(event.toString());
                for(DisplayedImage report : event.displayedImages())
                {
                    RestClient.ResponseSpec res = spec.header("pictureID", String.valueOf(report.pictureID()),
                            "runnerID", String.valueOf(report.runnerID()),
                            "userID", report.userID(),
                            "checkpointID", String.valueOf(report.checkpointID())).retrieve();
                    ResponseEntity<String> entity = res.toEntity(String.class);
                    if(!entity.getStatusCode().is2xxSuccessful())
                    {
                        System.err.println("runner tracker returned non successful code! \n" + entity.getBody());
                    }
                    pictureRepository.deleteById(new DBPictureIdentifier(report.pictureID(), report.runnerID(), report.userID()));
                }

            } catch (InterruptedException e) {
                System.err.println("Listener Thread interrupted! \n" + e.getMessage());
            }
        }

    }

    @RequestMapping("/reloadImages")
    public String reloadImages(Model model)
    {
        int result = getDefaultImages();
        model.addAttribute("message", "Reloaded " + result + " default images");
        return "upload";
    }

    @PostMapping("/event")
    public ResponseEntity<String> triggerRunnerUpdate(@RequestHeader int runnerID, @RequestHeader int checkpointID, @RequestHeader("Authorization") String token)
    {
        if(!token.equals(env.getProperty("AUTH_KEY")))
            return ResponseEntity.status(403).build();
        Set<String> users = trackedRunners.get(runnerID);
        if(users == null || users.isEmpty())
        {
            return ResponseEntity.status(404).body("No users are tracking this runner!");
        }
        List<DBPicture> pictures = pictureRepository.findPicturesWithRunnerFromUsers(runnerID, users);
        if(pictures == null || pictures.isEmpty())
        {
            return ResponseEntity.status(404).body("No pictures are present for this runner!");
        }
        for(DBPicture picture : pictures)
        {
            checkpointHandlers.get(checkpointID).addCandidate(runnerID, picture);
        }
        return ResponseEntity.ok().body(users.stream().toString());
    }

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
        if (image == null) {
            return "image found associated with runner was null!";
        }
        // TODO: screenCheckpointConnection.get(Integer.parseInt(checkpointID)).get(0).send(image); // Sends image to checkpoint
        try {
            ImageSelector manager = checkpointHandlers.get(Integer.parseInt(checkpointID));
            manager.addCandidate(image.getRunnerID(), image);
        }
        catch (NumberFormatException e) {
            return "Invalid checkpoint ID";
        }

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

    public ImageSelector registerScreenConnection(ScreenQueueWebsocketHandler conn, int checkpointNumber) {
        ImageSelector checkpointManager = checkpointHandlers.get(checkpointNumber);
        checkpointManager.registerScreen(conn);
        return checkpointManager;
    }

    public ImageSelector swapCheckpointRegistration(ScreenQueueWebsocketHandler conn, int oldCheckpoint, int newCheckpoint) {
        ImageSelector checkpointManager = checkpointHandlers.get(oldCheckpoint);
        checkpointManager.removeScreen(conn);
        checkpointManager = checkpointHandlers.get(newCheckpoint);
        checkpointManager.registerScreen(conn);
        return checkpointManager;
    }

    @NonNull
    public void removeScreen(ScreenQueueWebsocketHandler conn, int checkpoint) {
        ImageSelector checkpointManager = checkpointHandlers.get(checkpoint);
        checkpointManager.removeScreen(conn);
    }

    public DBPicture getImageFromDatabase(DBPicture matcherPattern) {
        Example<DBPicture> matcher = Example.of(matcherPattern, ExampleMatcher.matchingAny());
        DBPicture result = pictureRepository.findOne(matcher).orElseThrow();
        return result;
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
    public String uploadImage(Model model, @RequestPart String userID, @RequestPart String runnerID, @RequestPart MultipartFile image) throws IOException {

        DBPicture picture = new DBPicture(Integer.parseInt(runnerID), userID, image.getBytes(), image.getContentType());
        pictureRepository.save(picture);
        latestPicture = picture;
        model.addAttribute("message", "Image from " + userID + " to runner " + runnerID + " was sent successfully!");
        return "upload";
    }

    public String verifyUser(String userID) throws InvalidObjectException {

        var user = userRepository.findById(userID);
        return user.isPresent() ? user.get().getUserId() : null;


    }
}
