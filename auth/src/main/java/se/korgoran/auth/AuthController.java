package se.korgoran.auth;


import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.RSAPrivateKeySpec;
import java.util.Collections;

@RestController
@RequestMapping("/")

public class AuthController {

    private static final String subIdKey = "sub";
    private static final String audKey = "aud";
    private static final AuthType authType = AuthType.FIREBASE;
    @Value("${korgoranClientId}")
    private String korgoranClientId;
    @Value("${tokenInfoUrl}")
    private String tokenInfoUrl;
    @Value("${rsaPublicKey}")
    private String rsaPublicKey;
    @Value("${rsaPrivateKey}")
    private String rsaPrivateKey;

    public AuthController() {
    }

    @GetMapping("/")
    public String get(@RequestHeader("Authentication-Info") String authToken, @RequestBody String body) throws GeneralSecurityException, IOException, FirebaseAuthException {

        return switch (authType) {
            case GOOGLE -> googleAuth(authToken);
//            case FACEBOOK -> facebookAuth(authToken);
            case FIREBASE -> firebaseAuth(body);
            case AUTH0 -> auth0Auth(authToken);
            default -> "";
        };
    }

    private String auth0Auth(String authToken) throws NoSuchAlgorithmException, InvalidKeySpecException {
        DecodedJWT decodedJWT = null;
        try {
            Algorithm algorithm = null;//Algorithm.RSA256(rsaPublicKey, rsaPrivateKey);
            JWTVerifier verifier = JWT.require(algorithm)
                    // specify any specific claim validations
                    .withIssuer("auth0")
                    // reusable verifier instance
                    .build();

            decodedJWT = verifier.verify(authToken);
        } catch (JWTVerificationException exception){
            // Invalid signature/claims
        }
        return decodedJWT.getClaim(subIdKey).asString();
    }

    private String firebaseAuth(String authToken) throws FirebaseAuthException {
        FirebaseToken firebaseToken = FirebaseAuth.getInstance().verifyIdToken(authToken);
        if (firebaseToken == null) {
            return new JSONObject().put("error-description", "Invalid token").toString();
        }
        return firebaseToken.getUid();
    }

    private String googleAuth(String authToken) throws GeneralSecurityException, IOException {
        Payload payload = verifyGoogleToken(authToken);
        if (payload == null) {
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
        return "OK";
    }

    private Payload verifyGoogleToken(String authToken) throws GeneralSecurityException, IOException {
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

    enum AuthType {
        GOOGLE,
        FACEBOOK,
        FIREBASE,
        AUTH0
    }
}
