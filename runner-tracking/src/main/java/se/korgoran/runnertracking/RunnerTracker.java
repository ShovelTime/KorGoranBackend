package se.korgoran.runnertracking;

import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestTemplate;
import org.springframework.ui.Model;


import java.io.IOException;
import java.io.InvalidObjectException;
import java.util.*;

@RequestMapping("/track")
//@RestController
@Controller
@Configuration
public class RunnerTracker {

    @Autowired
    private RunnerRepository runnerRepository;
    //Stinky constant, but need more info on this first.
    public static final int CHECKPOINT_COUNT = 4;
    private RestTemplate restTemplate = new RestTemplate();

    private HashMap<Runner, HashSet<String>> registeredCallbacks = new HashMap<>(); //<RunnerID, List<ConnPaths>>

    // Mock Runner passing a checkpoint
    @PostMapping("/mock")
    public String sendData(@RequestParam Integer runnerID, @RequestParam Integer checkpointID) {
       // if runner exists
        if (runnerRepository.findById(runnerID).isEmpty()) throw new IllegalArgumentException();

        // if runner hasn't been shown an image already

        // For the 5km race there is only 5 checkpoints
        if (checkpointID < 1 || checkpointID > CHECKPOINT_COUNT) throw new IllegalArgumentException();

        // URL needs to be the actual server url later
        String screenManagerURL = "http://localhost:8082/screen/mock";

        // Create a MultiValueMap to hold the request parameters
        MultiValueMap<String, Integer> params = new LinkedMultiValueMap<>();
        params.add("runnerID", runnerID);
        params.add("checkpointID", checkpointID);

        restTemplate.postForObject(screenManagerURL, params, String.class);

        // Returns to the initial page
        return "mock-runner";
    }

    @GetMapping("/mock")
    public String mock() {
        return "mock-runner";
    }




    @GetMapping("/runner/{runnerID}")
    public String getRunner(HttpServletResponse response, @PathVariable("runnerID") int runnerID) throws IOException {
        Optional<Runner> runner = runnerRepository.findById(runnerID);
        if (runner.isPresent()) {
            JSONObject returnObject = new JSONObject(runner.get());
            return returnObject.toString();

        }
        else
        {
            response.sendError(404);
            return null;
        }
    }

    @PutMapping("/pretrack")
    public void preTrack(HttpServletResponse response, @RequestHeader int runnerID, @RequestHeader(required = false) Optional<String> userID) throws IOException {
        if (registeredCallbacks.containsKey(runnerID)) {
            HashSet<String> registeredUsers = registeredCallbacks.get(runnerID);
            if (userID.isPresent()) {
                registeredUsers.add(userID.get());
                response.setStatus(HttpServletResponse.SC_ACCEPTED);
            }
        }
        else
        {
            Optional<Runner> runnerSearch = runnerRepository.findById(runnerID);
            if (runnerSearch.isPresent()) {
                registeredCallbacks.put(runnerSearch.get(), new HashSet<>());
                if (userID.isPresent()) {
                    registeredCallbacks.get(runnerSearch.get()).add(userID.get());
                }
                response.setStatus(HttpServletResponse.SC_CREATED);
            }
            else {
                response.sendError(404);
            }
        }
    }

    public String verifyUser(String userToken) throws InvalidObjectException {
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
