package se.korgoran.auth;

import com.google.firebase.ErrorCode;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import jakarta.servlet.http.HttpServletResponse;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/")

public class AuthController {

    @Value("${backend.password}")
    private String key;

    @GetMapping("/user/{jwtToken}")
    public ResponseEntity<String> get(@PathVariable String jwtToken) {

        FirebaseToken firebaseToken;
        try {
            firebaseToken = FirebaseAuth.getInstance().verifyIdToken(jwtToken);
        }catch (FirebaseAuthException e){
            return ResponseEntity.status(HttpServletResponse.SC_UNAUTHORIZED).build();
        }

        JSONObject response = new JSONObject();
        response.put("isValid",true);
        response.put("key",this.key);
        response.put("userId",firebaseToken.getUid());
        return ResponseEntity.ok(response.toString());
    }
}
