package se.korgoran.auth;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

@RestController
@RequestMapping("/")

public class AuthController {

    @Value("${firebase.password}")
    private String firebaseJSON;

    @PostConstruct
    public void startFirebaseApp() throws IOException {
        System.out.println(firebaseJSON.charAt(0));
        InputStream serviceAccount = new ByteArrayInputStream(firebaseJSON.getBytes());
        FirebaseOptions options = new FirebaseOptions.Builder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
        FirebaseApp.initializeApp(options);
    }

    @GetMapping("/")
    public String get(@RequestBody String authToken) throws BadRequestException {
        JSONObject request;
        try {
            request = new JSONObject(authToken);
        }catch (Exception e){
            System.out.println("Error: " + e.getMessage());
            throw new BadRequestException();
        }
        JSONObject response = new JSONObject();
        response.put("isValid", isValidUser(request.getString("JWT")));
        return response.toString();
    }

    private boolean isValidUser(String authToken) {
        try {
            FirebaseToken firebaseToken = FirebaseAuth.getInstance().verifyIdToken(authToken);
            return firebaseToken.getClaims().get("aud").toString().equals("korgoran-21e1a");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return false;
    }
}
