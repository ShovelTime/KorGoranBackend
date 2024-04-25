package com.server.example.echo;

import org.junit.jupiter.api.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import com.server.example.echo.EchoController;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@RunWith(SpringRunner.class)
@ContextConfiguration(classes=EchoApplication.class)
@WebMvcTest(EchoController.class)
class EchoApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EchoController echoController;

    @Test
    void contextLoads() throws Exception {
        assertThat(echoController).isNotNull();
    }

    //THIS TEST IS TECHNICALLY INCORRECT BECAUSE GET IS INCORRECTLY IMPLEMENTED!!!!
    @Test
    void testReturns0OnFirstCall() throws Exception {
        this.mockMvc.perform(get("/echo")).andDo(print()).andExpect(status().isOk())
                .andExpect(content().string(containsString("0")));
    }


}