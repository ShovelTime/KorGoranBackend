package se.korgoran.screen.queue;

import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingException;
import com.google.firebase.messaging.Message;

public class Notification {

    private String runnerId;

    public Notification(String runnerId) {
        this.runnerId = runnerId;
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
                        .setBody("Runner " + runnerId + " has been updated.")
                        .build())
                .setTopic(runnerId)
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
