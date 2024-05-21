package se.korgoran.auth;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AuthController authController;

    private static final String token = "eyJhbGciOiJSUzI1NiIsImtpZCI6IjNjOTNjMWEyNGNhZjgyN2I4ZGRlOWY4MmQyMzE1MzY1MDg4YWU2MTIiLCJ0eXAiOiJKV1QifQ.eyJuYW1lIjoiRmVsaXggTGlkw7YiLCJwaWN0dXJlIjoiaHR0cHM6Ly9saDMuZ29vZ2xldXNlcmNvbnRlbnQuY29tL2EvQUNnOG9jTE1LQ0dwY0NVQjNKbGw0S2h4OHp0dnp1NlhjUFdBQ3I5WXBwdGltd0JFTzZtVERDYz1zOTYtYyIsImlzcyI6Imh0dHBzOi8vc2VjdXJldG9rZW4uZ29vZ2xlLmNvbS9rb3Jnb3Jhbi0yMWUxYSIsImF1ZCI6ImtvcmdvcmFuLTIxZTFhIiwiYXV0aF90aW1lIjoxNzE2Mjg0NTgwLCJ1c2VyX2lkIjoiNG0xaEZkc1VuY1BvYVFXZFJWMk1vWDJtNWxBMiIsInN1YiI6IjRtMWhGZHNVbmNQb2FRV2RSVjJNb1gybTVsQTIiLCJpYXQiOjE3MTYyODQ1ODAsImV4cCI6MTcxNjI4ODE4MCwiZW1haWwiOiJmZWxpeC5saWRvQGdtYWlsLmNvbSIsImVtYWlsX3ZlcmlmaWVkIjp0cnVlLCJmaXJlYmFzZSI6eyJpZGVudGl0aWVzIjp7Imdvb2dsZS5jb20iOlsiMTE3NjI2MDk3NDQ4MzEwMTQ2NTU4Il0sImVtYWlsIjpbImZlbGl4LmxpZG9AZ21haWwuY29tIl19LCJzaWduX2luX3Byb3ZpZGVyIjoiZ29vZ2xlL" +
            "mNvbSJ9fQ.Hrw7tz8jL9WHLi8p9kbUZ3rSg_sY3gSWbJ3SglsJDaYmFbeqN3s-xeHGfuYyIVcSUYlcVe_I2xD_sweO8dzU_z-DIjwiw0SGJwi13WJGid7J1pf5IQs5CwVx0WJrxeUG6huwAe0eOQ5ikvsb9NDqZl2AtMKlTPc0odxKX79cgS8ZtKafihWvGz-9agFp9z7YIxKMrBU-Bi_YUh0CgPC7WnghLfr-urPkEQ45vznbUh7myvYirvx-N1yl6Vc5QiBBJAc4950NyRa3L2Y15g2hekixsIlkJJJeduf0h0h43tUyden8IaZ0ZC6reDAeSeVJVyzXc2zO-ux_gzgjGs-bAA";


    @Test
    void contextLoads() {
        assertThat(authController).isNotNull();
    }

    @Test
    void invalidTokenReturnsUserIsInvalid() throws Exception {
        MockHttpServletRequestBuilder requestBuilder = get("/user/INVALID_TOKEN");
        mockMvc.perform(requestBuilder)
        .andDo(print())
        .andExpect(status().is(401));
    }


    @Test
    void validTokenReturnsBodyContainsKey() throws Exception {
        MockHttpServletRequestBuilder requestBuilder = get("/user/"+token);
        String body = "{\"isValid\":true,\"key\":\"abc123\"}";

        mockMvc.perform(requestBuilder)
                .andDo(print())
                .andExpect(status().is(200))
                .andExpect(content().string(containsString(body)));
    }
}
