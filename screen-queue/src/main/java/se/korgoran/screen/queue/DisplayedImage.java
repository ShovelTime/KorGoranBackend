package se.korgoran.screen.queue;

import se.korgoran.helper.DBPicture;

public record DisplayedImage(int checkpointID, int runnerID, long pictureID, String userID) {
    public DisplayedImage(int checkpointID, DBPicture picture)
    {
        this(checkpointID, picture.getRunnerID(), picture.getPictureID(), picture.getUserID());
    }
}
