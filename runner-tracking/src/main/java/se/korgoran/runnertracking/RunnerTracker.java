package se.korgoran.runnertracking;

import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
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
    //Stinky constant, but need more info on this first.
    public static final int CHECKPOINT_COUNT = 4;

    private HashMap<Runner, HashSet<String>> registeredCallbacks; //<RunnerID, List<ConnPaths>>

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


}
