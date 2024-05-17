package se.korgoran.auth;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

@RestController
@RequestMapping("/")

public class AuthController {

//    @Value("${firebase.password}")
//    private String key;
//


//    @PostConstruct
//    public void startFirebaseApp() throws IOException, URISyntaxException {
//        Path path = Path.of(AuthController.class.getResource("key/korgoran-21e1a-firebase-adminsdk-cwa4t-a6b8840a20.json").toURI());
//        try (Stream<String> lines = Files.lines(path)) {
//            String firebaseJson = lines.reduce("", (s1, s2) -> s1 + s2);
////            String parsedKey = key.contains("\n") ? key : key;
//            firebaseJson = firebaseJson.replace("\"private_key\": \"\"", "\"private_key\": \"" + key + "\"");
//            InputStream serviceAccount = new ByteArrayInputStream(firebaseJson.getBytes());
//            FirebaseOptions options = new FirebaseOptions.Builder().setCredentials(GoogleCredentials.fromStream(serviceAccount)).build();
//            FirebaseApp.initializeApp(options);
//        }
//    }

//    private String parseKey(String key) {
//        String modifiedKey = key.replace("-----BEGIN PRIVATE KEY-----", "");
//        modifiedKey = modifiedKey.replace("-----END PRIVATE KEY-----", "");
//
//        int charAmount = 64;
//        StringBuilder sb = new StringBuilder();
//        for (int i = 0; i < modifiedKey.length(); i += charAmount) {
//            sb.append(modifiedKey.substring(i, Math.min(modifiedKey.length(), i + charAmount)));
//            sb.append("\n");
//        }
//        sb.append("-----END PRIVATE KEY-----\n");
//        modifiedKey = sb.toString();
//        return "-----BEGIN PRIVATE KEY-----\n" + modifiedKey;
//    }

    @GetMapping("/")
    public String get(@RequestBody String authToken) throws BadRequestException {
        JSONObject request;
        try {
            request = new JSONObject(authToken);
        } catch (Exception e) {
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
