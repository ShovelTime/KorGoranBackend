package se.korgoran.auth;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/")

public class AuthController {

    @GetMapping("/user/{jwtToken}")
    public String get(@PathVariable String jwtToken) throws BadRequestException {
        JSONObject response = new JSONObject();
        response.put("isValid", isValidUser(jwtToken));
        return response.toString();
    }

    @DeleteMapping("/user/{jwtToken}")
    public ResponseEntity<?> delete(@PathVariable String jwtToken) throws BadRequestException {
        if(!isValidUser(jwtToken)) {
            return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
        }
        JSONObject response = new JSONObject();
        return new ResponseEntity<>("", HttpStatus.OK);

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
