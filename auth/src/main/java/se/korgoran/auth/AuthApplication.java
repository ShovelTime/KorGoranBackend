package se.korgoran.auth;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

import java.io.*;

@SpringBootApplication
public class AuthApplication extends SpringBootServletInitializer {

    @Value("${spring.firebase.password}")
    private static String firebaseJSON;

    public static void main(String[] args) throws IOException {
        //startFirebaseApp();
        SpringApplication.run(AuthApplication.class, args);
    }

    public static void startFirebaseApp() throws IOException {
        System.out.println(firebaseJSON.charAt(0));
        InputStream serviceAccount = new ByteArrayInputStream(firebaseJSON.getBytes());
        FirebaseOptions options = new FirebaseOptions.Builder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
        FirebaseApp.initializeApp(options);
    }
}
