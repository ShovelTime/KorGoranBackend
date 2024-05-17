package se.korgoran.runnertracking;

import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.*;

@RequestMapping("/")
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



}
