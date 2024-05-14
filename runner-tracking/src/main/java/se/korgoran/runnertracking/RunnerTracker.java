package se.korgoran.runnertracking;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;

@RequestMapping("/")
@RestController
public class RunnerTracker {


    private HashMap<Integer, List<String>> registeredCallbacks; //<RunnerID, List<ConnPaths>>

    @GetMapping("/runner/{runnerID}")

}
