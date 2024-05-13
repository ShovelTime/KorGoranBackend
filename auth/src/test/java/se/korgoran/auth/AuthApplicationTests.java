package se.korgoran.auth;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import lombok.extern.log4j.Log4j2;
import org.json.JSONObject;
import org.junit.jupiter.api.*;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockserver.model.NottableString.string;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Log4j2
@RunWith(SpringRunner.class)
@ContextConfiguration(classes=AuthController.class)
@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ActiveProfiles("test")
class AuthApplicationTests {
    @Autowired
    private MockMvc mockMvc;

    private MockServerConfig mockServerConfig;

    @Autowired
    private AuthController authController;

    @BeforeAll
    public void startServer() throws IOException {
        try {
            AuthApplication.startFirebaseApp();
        }
        catch (Exception e) {
            fail("Could not start Firebase app");

        }
        mockServerConfig = new MockServerConfig();
        mockServerConfig.registerAuthTokenEndPoint();
    }


    @AfterAll
    public void tearDown() {
        mockServerConfig.stopServer();
    }

//    @Test
//    public void testGetInstance() {
//        FirebaseApp.initializeApp(firebaseOptions);
//        FirebaseAuth defaultAuth = FirebaseAuth.getInstance();
//        assertNotNull(defaultAuth);
//        assertSame(defaultAuth, FirebaseAuth.getInstance());
//    }


    @Test
    void contextLoads() {
    }

//    @Test
//    void invalidTokenReturnsUserIsInvalid() throws Exception {
//        JSONObject request = new JSONObject();
//        request.put("JWT", "INVALID_TOKEN");
//
//        MockHttpServletRequestBuilder requestBuilder = get("/").content(request.toString());
//
//        mockMvc.perform(requestBuilder)
//        .andDo(print())
//        .andExpect(status().is(200))
//        .andExpect(content().string(containsString("{\"isValid\":false}")));
//    }
//
//    @Test
//    void badRequestExceptionThrownWhenInvalidJson() throws Exception {
//        String request = "INVALID_JSON";
//        MockHttpServletRequestBuilder requestBuilder = get("/").content(request);
//
//        mockMvc.perform(requestBuilder)
//                .andDo(print())
//                .andExpect(status().is(400));
//    }
}
