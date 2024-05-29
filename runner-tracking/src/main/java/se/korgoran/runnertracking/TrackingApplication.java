package se.korgoran.runnertracking;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.context.event.EventListener;

import java.io.ByteArrayInputStream;
import java.io.IOException;

@SpringBootApplication
public class TrackingApplication extends SpringBootServletInitializer {

    @Value("${FIREBASE_PKEY}")
    private String json;

    public static void main(String[] args) {
        SpringApplication.run(TrackingApplication.class, args);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void loadFirebase() throws IOException {

        if(FirebaseApp.getApps().isEmpty()){
            ByteArrayInputStream serviceAccount = new ByteArrayInputStream(json.getBytes());
            FirebaseOptions options = new FirebaseOptions.Builder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
            FirebaseApp.initializeApp(options);
        }
    }

}
