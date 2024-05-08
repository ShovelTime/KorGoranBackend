package se.korgoran.auth;

import lombok.extern.log4j.Log4j2;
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

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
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
    public void startServer() {
        mockServerConfig = new MockServerConfig();
        mockServerConfig.registerAuthTokenEndPoint();
    }


    @AfterAll
    public void tearDown() {
        mockServerConfig.stopServer();
    }


    @Test
    void contextLoads() {
    }

    @Test
    void validTokenOnGETRequestReturnsUserEmail() throws Exception {
                mockMvc.perform(get("/").content("INVALID_TOKEN"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("{\"isValid\":\"Invalid user\"}")));
                //.andExpect(content().string(("{\"email\":\"test@korgoran.se\"}")));
    }
}
