package se.korgoran.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

@RestController
@RequestMapping("/")

public class AuthController {

    private static final String subIdKey = "sub";
    private static final String audKey = "aud";

    @Value("${korgoranClientId}")
    private String korgoranClientId;// = "283490818005-e8m7fhfb36h2unmd4svqgk7tl0b2668l.apps.googleusercontent.com";

    @Value("${tokenInfoUrl}")
    private String tokenInfoUrl;// = "https://www.googleapis.com/oauth2/v3/tokeninfo?access_token=";


    public AuthController() {
    }

    @GetMapping("/")
    public String get(@RequestHeader("Authentication-Info") String authToken) {
        JSONObject response = requestTokenInfo(authToken);
        if(response == null){
            return new JSONObject().put("error-description", "Something went wrong during authentication").toString();
        }

        String aud = getAud(response);
        if(aud == null || !aud.equals(korgoranClientId)){
            return new JSONObject().put("error-description", "Token not intended for this service").toString();
        }

        String subId = getSubId(response);
        if(subId == null){
            return new JSONObject().put("error-description", "No sub id in token").toString();
        }

        return new JSONObject().put("User-email", response.get("email")).toString();
    }

    private JSONObject requestTokenInfo(String authToken) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(tokenInfoUrl +authToken.split(" ")[1].strip())) // authToken is in the format "Bearer <token>"
                .GET()
                .build();

        try {
            HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            return new JSONObject(response.body());
        }catch (IOException | InterruptedException e){
            return null;
        }
    }

    private String getAud(JSONObject tokenInfoResponse){
        return tokenInfoResponse.has(audKey) ? tokenInfoResponse.getString(audKey) : null;
    }

    private String getSubId(JSONObject tokenInfoResponse) {
        return tokenInfoResponse.has(subIdKey) ? tokenInfoResponse.getString(subIdKey) : null;
    }
}
