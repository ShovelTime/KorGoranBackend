package se.korgoran.auth;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import java.io.FileInputStream;
import java.io.IOException;

@SpringBootApplication
public class AuthApplication extends SpringBootServletInitializer {

    public static void main(String[] args) throws IOException {
        String path = AuthApplication.class.getResource("key/korgoran-21e1a-firebase-adminsdk-cwa4t-44a10205ba.json").getPath();
        FileInputStream serviceAccount = new FileInputStream(path);
        FirebaseOptions options = new FirebaseOptions.Builder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
        FirebaseApp.initializeApp(options);
        SpringApplication.run(AuthApplication.class, args);
    }

}
