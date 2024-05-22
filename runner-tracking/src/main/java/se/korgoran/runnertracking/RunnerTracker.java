package se.korgoran.runnertracking;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.*;

@RequestMapping("/track")
@RestController
public class RunnerTracker {

    @Autowired
    private RunnerRepository runnerRepository;
    Gson gson = new Gson();
    //Stinky constant, but need more info on this first.
    public static final int CHECKPOINT_COUNT = 4;

    private HashMap<Runner, List<String>> registeredCallbacks; //<RunnerID, List<ConnPaths>>

    @GetMapping("/runner/{runnerID}")
    public String getRunner(HttpServletResponse response, @PathVariable("runnerID") int runnerID) throws IOException {
        Optional<Runner> runner = runnerRepository.findById(runnerID);
        if (runner.isPresent()) {
            return gson.toJson(runner.get());

        }
        else
        {
            response.sendError(404);
            return null;
        }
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

    }


}
