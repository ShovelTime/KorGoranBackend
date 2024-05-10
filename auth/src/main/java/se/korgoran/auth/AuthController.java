package se.korgoran.auth;


import com.auth0.jwt.JWT;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.google.api.client.json.Json;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/")

public class AuthController {
    /*
    private final PrivateKey privateKey;
    private final String rsaPrivateKey;
    private final String publicKey;
*/
    public AuthController() throws Exception {
       /*
        String privateKeyContent = Files.lines(Path.of(AuthController.class.getResource("key/private").getPath())).collect(Collectors.joining());
        this.privateKey = getPrivateKey(privateKeyContent);
        this.rsaPrivateKey = privateKeyContent;

        String publicKeyContent = Files.lines(Path.of(AuthController.class.getResource("key/public").getPath())).collect(Collectors.joining());
        this.publicKey = publicKeyContent
        */
    }

    @GetMapping("/")
    public String get(@RequestBody String authToken) {
        JSONObject json = new JSONObject();
        json.put("isValid", isValidUser(authToken));
        return json.toString();
    }

    private String isValidUser(String authToken) {
        try {
            DecodedJWT decodedJWT = JWT.decode(authToken);
            return decodedJWT.getAudience().get(0).contains("korgoran-21e1a") ? "Valid user" : "Invalid user";
            //FirebaseToken firebaseToken = FirebaseAuth.getInstance().verifyIdToken(authToken);
            //return firebaseToken.getUid();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        return "Invalid user";
    }
/*
    private PrivateKey getPrivateKey(String privateKeyContent) throws Exception {
        KeyFactory kf = KeyFactory.getInstance("RSA");
        PKCS8EncodedKeySpec keySpecPKCS8 = new PKCS8EncodedKeySpec(Base64.getDecoder().decode(privateKeyContent));
        return kf.generatePrivate(keySpecPKCS8);
    }
    */
}
