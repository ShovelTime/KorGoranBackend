package com.korgoran.auth;

import lombok.extern.log4j.Log4j2;
import org.junit.Assert;
import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Log4j2
@RunWith(SpringRunner.class)
@ContextConfiguration(classes=AuthController.class)
@WebMvcTest(AuthController.class)
class AuthApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthController authController;

    @Test
    void contextLoads() {
    }

    @Test
    void validTokenOnGETRequestReturnsUserEmail() throws Exception {
        setAuthControllerTokenInfoUrl("http://localhost:8080/");

        mockMvc.perform(get("/").header("Authentication-Info", "Bearer 1233123123"))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("0")));

        assertTrue(false);
    }

    private void setAuthControllerTokenInfoUrl(String url) {
        try {
            Field field = authController.getClass().getDeclaredField("tokenInfoUrl");
            field.setAccessible(true);

            Field modifiers = Field.class.getDeclaredField("modifiers");
            modifiers.setAccessible(true);
            modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);

            field.set(authController, url);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }
}
