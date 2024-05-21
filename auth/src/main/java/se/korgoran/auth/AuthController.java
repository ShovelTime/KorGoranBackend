package se.korgoran.auth;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/")

public class AuthController {

    @Value("${BACKEND_KEY}")
    private String key;

    @GetMapping("/user/{jwtToken}")
    public ResponseEntity<String> get(@PathVariable String jwtToken) {
        JSONObject response = new JSONObject();
        boolean userIsValid = isValidUser(jwtToken);
        if(!userIsValid){
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).build();
        }
        response.put("isValid",true);
        response.put("key",this.key);
        return ResponseEntity.ok(response.toString());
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
