package se.korgoran.runnertracking;

//import com.google.gson.Gson;

import jakarta.servlet.http.HttpServletResponse;
import org.apache.tomcat.util.http.parser.Authorization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.client.RestTemplate;
import org.springframework.ui.Model;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.handler.PerConnectionWebSocketHandler;
import se.korgoran.helper.Runner;
import se.korgoran.helper.RunnerRepository;
import se.korgoran.helper.User;
import se.korgoran.helper.UserRepository;


import java.io.IOException;
import java.util.*;

@EnableJpaRepositories(basePackages = "se.korgoran.helper")
@EntityScan(basePackages = "se.korgoran.helper")
@RequestMapping("/track")
@Controller
@Configuration
public class RunnerTracker implements WebSocketConfigurer {

    @Autowired
    private RunnerRepository runnerRepository;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private Environment env;
    //Gson gson = new Gson();
    //Stinky constant, but need more info on this first.
    public static final int CHECKPOINT_COUNT = 4;
    private HashMap<Runner, HashSet<String>> registeredCallbacks = new HashMap<>(); //<RunnerID, List<ConnPaths>>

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
        populateRunners();
        addRunnersToPage(model);
        return "mock-runner";
    }

    private void addRunnersToPage(Model model) {
        Iterable<Runner> runners = runnerRepository.findAll();
        model.addAttribute("runners", runners);
    }

    // Creates 20 new runners and saves it to runnerRepository
    // (they get numbers not starting from 0)
    private void populateRunners() {
        for (int i = 1; i < 21; i++) {
            Runner runner = new Runner(i, "Runner " + i);
            runnerRepository.save(runner);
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
    public void preTrack(HttpServletResponse response, @RequestHeader int runnerID, @RequestHeader String userID, @RequestHeader("Authorization") String token) throws IOException {
        if(!verifyToken(token))
        {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return;
        }
        Optional<Runner> runnerSearch = runnerRepository.findById(runnerID);
        if(!runnerSearch.isPresent()) {
            response.setStatus(HttpStatus.BAD_REQUEST.value());
            return;
        }

        Runner runner = runnerSearch.get();
        if (registeredCallbacks.containsKey(runner)) {
            if(!registeredCallbacks.get(runner).contains(userID))
            {
                registeredCallbacks.get(runner).add(userID);
            }
            response.setStatus(HttpStatus.ACCEPTED.value());

        } else {
            registeredCallbacks.put(runnerSearch.get(), new HashSet<>(List.of(userID)));
            response.setStatus(HttpStatus.CREATED.value());
        }


    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        PerConnectionWebSocketHandler beanSocket = new PerConnectionWebSocketHandler(RunnerMessageWebsocketHandler.class);
        beanSocket.setBeanFactory(new RunnerWebsocketFactory(this));
        registry.addHandler(beanSocket, "/ws-notify");
    }

    public String verifyUser(String userID)
    {
        Optional<User> result = userRepository.findById(userID);
        return result.isPresent() ? result.get().getUserId() : null;
    }

    public boolean verifyToken(String token)
    {
        return token.equals(env.getProperty("AUTH_KEY"));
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
