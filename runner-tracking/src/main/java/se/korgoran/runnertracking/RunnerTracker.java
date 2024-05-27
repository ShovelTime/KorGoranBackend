package se.korgoran.runnertracking;

//import com.google.gson.Gson;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.client.RestTemplate;
import org.springframework.ui.Model;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.PerConnectionWebSocketHandler;
import se.korgoran.helper.*;


import java.io.IOException;
import java.util.*;

@EnableJpaRepositories(basePackages = "se.korgoran.helper")
@EntityScan(basePackages = "se.korgoran.helper")
@RequestMapping("/track")
@Controller
@Configuration
public class RunnerTracker implements WebSocketConfigurer {

    @Autowired
    private UserFollowedRunnerRepository userFollowedRunnerRepository;
    @Autowired
    private RunnerRepository runnerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Environment env;
    //Gson gson = new Gson();
    //Stinky constant, but need more info on this first.
    public static final int CHECKPOINT_COUNT = 4;
    private HashMap<Runner, HashSet<String>> registeredCallbacks = new HashMap<>(); //<RunnerID, List<userID>>
    private HashMap<String, RunnerMessageWebsocketHandler> webSocketConnections = new HashMap<>();

    @Autowired
    private RestTemplate restTemplate;

    // Mock Runner passing a checkpoint
    @PostMapping("/mock")
    public String sendData(@RequestParam Integer runnerID, @RequestParam Integer checkpointID, Model model) throws IOException {
//        Optional <se.korgoran.db.Runner> runner = runnerRepository.findById(runnerID);
        Optional<Runner> runner = runnerRepository.findById(runnerID);

        if (runner.isEmpty()) {
            model.addAttribute("message", "Runner not found");
            addRunnersToPage(model);
            return "mock-runner";
        } else if (runner.get().getSeenImages() > 0) {
            model.addAttribute("message", "Runner has already been shown image");
            addRunnersToPage(model);
            return "mock-runner";
        } else if (checkpointID < 1 || checkpointID > CHECKPOINT_COUNT) {
            model.addAttribute("message", "Invalid checkpoint ID");
            addRunnersToPage(model);
            return "mock-runner";
        }

        String screenManagerURL = "http://localhost:8080/screenqueue/screen/mock"; // URL needs to be the actual server url later?
        MultiValueMap<String, Integer> params = new LinkedMultiValueMap<>();
        params.add("runnerID", runnerID);
        params.add("checkpointID", checkpointID);

        // This sends the runnerID and checkpointID bundled as an object and returns an int
        // 0 means the runner had no associated image, 1 means it had
        Integer res = restTemplate.postForObject(screenManagerURL, params, Integer.class);

        if (res != null && res == 0) {
            model.addAttribute("message", "No image associated with runner");
            addRunnersToPage(model); // Needs to re-add the list of runners before refreshing the page
            return "mock-runner";
        }
        runner.get().incrementSeenImages(); // The runner has now seen 1 more image so we increment.
        runnerRepository.save(runner.get()); // This is then updated to the database

        addRunnersToPage(model); // Needs to re-add the list of runners before refreshing the page
        return "mock-runner";
    }

    @GetMapping("/mock")
    public String mock(Model model) {
        //populateRunners();
        addRunnersToPage(model);
        return "mock-runner";
    }

    private void addRunnersToPage(Model model) {
        Iterable<Runner> runners = runnerRepository.findAll();
        model.addAttribute("runners", runners);
    }

    // Creates 150 new runners and saves it to runnerRepository
    // (they get numbers not starting from 0)
    @EventListener(ApplicationStartedEvent.class)
    private void SetupData()
    {
        populateRunners();
        fetchPersistentData();
    }

    private void populateRunners() {
        List<Runner> runners = runnerRepository.findAll();
        Collections.sort(runners);
        for (int i = 1; i <= 150; i++) {
            if(!runners.contains(i));
            Runner runner = new Runner(i, "Runner " + i);
            runnerRepository.save(runner);

        }
    }

    private void fetchPersistentData()
    {
        Iterable<UserFollowedRunner> userFollowedRunners = userFollowedRunnerRepository.findAll();
        for(UserFollowedRunner userFollowedRunner : userFollowedRunners) {
            Runner runner = userFollowedRunner.getRunner();
            User user = userFollowedRunner.getUser();
            HashSet<String> set = registeredCallbacks.getOrDefault(runner ,new HashSet<>());
            set.add(user.getUserId());
            registeredCallbacks.putIfAbsent(runner, set);
        }
    }


//    @GetMapping("/runner/{runnerID}")
//    public String getRunner(HttpServletResponse response, @PathVariable("runnerID") int runnerID) throws IOException {
//        Optional<Runner> runner = runnerRepository.findById(runnerID);
//        if (runner.isPresent()) {
//            return gson.toJson(runner.get());
//
//        }
//        else
//        {
//            response.sendError(404);
//            return null;
//        }
//    }

    @PostMapping("/pretrack")
    public ResponseEntity<String> preTrack(@RequestHeader int runnerID, @RequestHeader String userID, @RequestHeader("Authorization") String token) throws IOException {
        if(!verifyToken(token))
        {
            return ResponseEntity.status(HttpStatus.FORBIDDEN.value()).build();
        }
        if(verifyUser(userID) == null || !verifyRunner(runnerID))
        {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).build();
        }
        try {
            Optional<Runner> runnerSearch = runnerRepository.findById(runnerID);
            if (!runnerSearch.isPresent()) {
                return ResponseEntity.status(HttpStatus.I_AM_A_TEAPOT).build(); // should be impossible, but you never know.
            }

            Runner runner = runnerSearch.get();
            if (registeredCallbacks.containsKey(runner)) {
                if (!registeredCallbacks.get(runner).contains(userID)) {
                    registeredCallbacks.get(runner).add(userID);
                    User user = userRepository.findById(userID).get();
                    userFollowedRunnerRepository.save(new UserFollowedRunner(user, runner, runner.getName()));
                }
                return ResponseEntity.accepted().build();

            } else {

                registeredCallbacks.put(runnerSearch.get(), new HashSet<>(List.of(userID)));
                User user = userRepository.findById(userID).get();
                userFollowedRunnerRepository.save(new UserFollowedRunner(user, runner, runner.getName()));

                return ResponseEntity.status(HttpStatus.CREATED).build();
            }
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @DeleteMapping("/pretrack")
    public ResponseEntity<String> unfollow(@RequestHeader int runnerID, @RequestHeader String userID, @RequestHeader("Authorization") String token) throws IOException {
        try {
            if (!verifyToken(token)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN.value()).build();
            }
            if (verifyUser(userID) == null || !verifyRunner(runnerID)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST.value()).build();
            }

            Runner runner = runnerRepository.findById(runnerID).get();
            if (registeredCallbacks.containsKey(runner)) {
                Set<String> users = registeredCallbacks.get(runner);
                User user = userRepository.findById(userID).get();
                if (users.contains(userID)) {
                    users.remove(userID);
                    userFollowedRunnerRepository.delete(new UserFollowedRunner(user, runner, runner.getName()));
                    if (users.isEmpty()) {
                        registeredCallbacks.remove(runner);
                    }
                    return ResponseEntity.accepted().build();
                }
            }
            return ResponseEntity.notFound().build();
        }
        catch (Exception e)
        {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    public String verifyUser(String userID)
    {
        Optional<User> result = userRepository.findById(userID);
        return result.isPresent() ? result.get().getName() : null;
    }

    public boolean verifyToken(String token)
    {
        return token.equals(env.getProperty("AUTH_KEY"));
    }

    public boolean verifyRunner(Integer runnerID)
    {
        return runnerRepository.findById(runnerID).isPresent();
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        PerConnectionWebSocketHandler beanSocket = new PerConnectionWebSocketHandler(RunnerMessageWebsocketHandler.class);
        beanSocket.setBeanFactory(new RunnerWebsocketFactory(this));
        registry.addHandler(beanSocket, "/ws-notify");
    }

//    public boolean track(Integer runnerID) throws NoSuchElementException
//    {
//        Runner runner = null;
//        if (registeredCallbacks.containsKey(runnerID)) {
//
//            runner = registeredCallbacks.keySet().stream().filter(r -> r.equals(runnerID)).findFirst().get();
//
//        }
//        else
//        {
//            Optional<Runner> runnerSearch = runnerRepository.findById(runnerID);
//            if (runnerSearch.isPresent()) {
//                runner = runnerSearch.get();
//            }
//            else {
//                throw new NoSuchElementException("Runner doesnt exist!");
//            }
//        }
//
//    }


}
