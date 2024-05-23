package se.korgoran.runnertracking;

//import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Controller;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.ui.Model;


import java.io.IOException;
import java.util.*;



@RequestMapping("/track")
//@RestController
@Controller
@Configuration
public class RunnerTracker {

    @Autowired
    private RunnerRepository runnerRepository;

    private RestTemplate restTemplate = new RestTemplate();


    //    Gson gson = new Gson();
    //Stinky constant, but need more info on this first.
    public static final int CHECKPOINT_COUNT = 4;

    private HashMap<Runner, List<String>> registeredCallbacks; //<RunnerID, List<ConnPaths>>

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
//            return gson.toJson(runner.get());

        }
        else
        {
            response.sendError(404);
            return null;
        }
        return null;

    }

    @PutMapping("/pretrack")
    public void preTrack(HttpServletResponse response, @RequestBody int runnerID) throws IOException {
        Runner runner = null;
        if (registeredCallbacks.containsKey(runnerID)) {

            runner = registeredCallbacks.keySet().stream().filter(r -> r.equals(runnerID)).findFirst().get();

        }
        else
        {
            Optional<Runner> runnerSearch = runnerRepository.findById(runnerID);
            if (runnerSearch.isPresent()) {
                runner = runnerSearch.get();
            }
            else {
                response.sendError(404);
                return;
            }
        }


    }

    public boolean track(Integer runnerID) throws NoSuchElementException
    {
        Runner runner = null;
        if (registeredCallbacks.containsKey(runnerID)) {

            runner = registeredCallbacks.keySet().stream().filter(r -> r.equals(runnerID)).findFirst().get();

        }
        else
        {
            Optional<Runner> runnerSearch = runnerRepository.findById(runnerID);
            if (runnerSearch.isPresent()) {
                runner = runnerSearch.get();
            }
            else {
                throw new NoSuchElementException("Runner doesnt exist!");
            }
        }
        return false;

    }


}
