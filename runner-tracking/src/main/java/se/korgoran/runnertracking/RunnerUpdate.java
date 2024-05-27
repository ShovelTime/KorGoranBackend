package se.korgoran.runnertracking;

import org.json.JSONObject;
import se.korgoran.helper.Runner;


public class RunnerUpdate implements RunnerTrackingWebSocketMessage {

    private int runnerID, checkpointPassed;
    private long[] times;

    public RunnerUpdate(Runner runner)
    {
        this(runner.getPatchNumber(), runner.getLastCheckpoint(), new long[RunnerTracker.CHECKPOINT_COUNT]);
    }

    public RunnerUpdate(int runnerID, int checkpointPassed, long[] times)
    {
        this.runnerID = runnerID;
        this.checkpointPassed = checkpointPassed;
        this.times = times;
    }

    @Override
    public JSONObject getJSON() {
        JSONObject result = new JSONObject();
        result.put("runnerID", runnerID);
        result.put("checkpoint_passed", checkpointPassed);
        result.put("checkpoint_times", times);
        return result;
    }
}
