package se.korgoran.runnertracking;

import com.google.firebase.messaging.*;

public class Notification {

    private String runnerId;

    private String checkpointID;

    private String pictureID;
    private String userID;

    public Notification(String runnerId, String checkpointID, String pictureID, String userID) {
        this.runnerId = runnerId;
        this.checkpointID = checkpointID;
        this.pictureID = pictureID;
        this.userID = userID;
    }

    public String getRunnerId() {
        return runnerId;
    }

    public void setRunnerId(String runnerId) {
        this.runnerId = runnerId;
    }

    public boolean send() {
        // See documentation on defining a message payload.
        Message message = Message.builder()
                .setNotification(com.google.firebase.messaging.Notification.builder()
                        .setTitle("Korgoran Runner")
                        .setBody("Runner " + runnerId + " had image " + pictureID + " displayed at checkpoint " + checkpointID + ".")
                        .build())
                .setTopic(runnerId + "/" + userID)
                .build();
        // Send a message to the devices subscribed to the provided topic.
        try {
            String response = FirebaseMessaging.getInstance().send(message);
            // Response is a message ID string.
            System.out.println("Successfully sent message: " + response);
            return true;
        } catch (FirebaseMessagingException e) {
            e.printStackTrace();
            return false;
        }
    }
}
