package se.korgoran.auth;


import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;


import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.GeneralSecurityException;
import java.util.Collections;

@RestController
@RequestMapping("/")

public class AuthController {

    private static final String subIdKey = "sub";
    private static final String audKey = "aud";

    @Value("${korgoranClientId}")
    private String korgoranClientId;

    @Value("${tokenInfoUrl}")
    private String tokenInfoUrl;


    public AuthController() {
    }

    @GetMapping("/")
    public String get(@RequestHeader("Authentication-Info") String authToken) throws GeneralSecurityException, IOException {

        Payload payload = verifyToken(authToken);
        if(payload == null){
            return new JSONObject().put("error-description", "Invalid token").toString();
        }
        // Print user identifier
        String userId = payload.getSubject();
        System.out.println("User ID: " + userId);

        // Get profile information from payload
        String email = payload.getEmail();
        boolean emailVerified = payload.getEmailVerified();
        String name = (String) payload.get("name");
        String pictureUrl = (String) payload.get("picture");
        String locale = (String) payload.get("locale");
        String familyName = (String) payload.get("family_name");
        String givenName = (String) payload.get("given_name");
        payload.get("");

        return name;
    }

    private Payload  verifyToken(String authToken) throws GeneralSecurityException, IOException {
        GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                .setAudience(Collections.singletonList(korgoranClientId))
                .build();
        GoogleIdToken idToken = verifier.verify(authToken);
        if (idToken != null) {
            return idToken.getPayload();
        } else {
            return null;
        }
    }
}
