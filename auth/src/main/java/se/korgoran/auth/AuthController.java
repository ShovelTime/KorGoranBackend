package se.korgoran.auth;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/")

public class AuthController {

    public AuthController() throws IOException {
        AuthApplication.startFirebaseApp();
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
