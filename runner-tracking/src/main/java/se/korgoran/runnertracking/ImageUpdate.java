package se.korgoran.runnertracking;

import org.json.JSONObject;

public class ImageUpdate implements RunnerTrackingWebSocketMessage {

    int pictureID, runnerID;
    boolean displayed; //true if show, false if removed.

    public ImageUpdate(int pictureID, int runnerID, boolean displayed) {
        this.pictureID = pictureID;
        this.runnerID = runnerID;
        this.displayed = displayed;
    }

    @Override
    public JSONObject getJSON() {
        JSONObject result = new JSONObject();
        result.put("pictureID", pictureID);
        result.put("runnerID", runnerID);
        result.put("displayed", displayed);
        return result;
    }
}
