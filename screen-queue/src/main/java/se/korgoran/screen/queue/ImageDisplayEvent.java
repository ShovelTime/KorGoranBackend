package se.korgoran.screen.queue;

public record ImageDisplayEvent (int checkpointID, int runnerID, int pictureID , String userID) {
}
