package se.korgoran.runnertracking;

import org.json.JSONObject;

public class ImageUpdate implements RunnerTrackingWebSocketMessage {

    long pictureID;
    int runnerID, checkpointID;
     //true if show, false if removed.

    public ImageUpdate(long pictureID, int runnerID, int checkpointID) {
        this.pictureID = pictureID;
        this.runnerID = runnerID;
        this.checkpointID = checkpointID;
    }

    @Override
    public JSONObject getJSON() {
        JSONObject result = new JSONObject();
        result.put("pictureID", pictureID);
        result.put("runnerID", runnerID);
        result.put("checkpointID", checkpointID);
        return result;
    }
}
