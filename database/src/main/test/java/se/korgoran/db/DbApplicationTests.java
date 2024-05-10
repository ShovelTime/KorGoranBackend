package se.korgoran.db;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.hamcrest.Matchers.containsString;

import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

//TODO: ADD MORE AND BETTER TESTS?!
@SpringBootTest
@AutoConfigureMockMvc
@DataJpaTest
class DbApplicationTests {


    @Autowired
    private DatabaseController controller;

    @Autowired
    private MockMvc mock;

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository repository;

    private String testName = "ADAM";

    /*
    @Test
    void testExample() throws Exception {
        this.entityManager.persist(new User("sboot", "bububub"));
        User user = this.repository.findById("sboot").get();
        assertThat(user.getUserId()).isEqualTo("sboot");
        assertThat(user.getName()).isEqualTo("1234");
    }

*/



    //"Sanity Check"
    @Test
    void contextLoads() {
        assertThat(controller).isNotNull();
    }
/*
    @Test
    void shouldReturnDefaultMessage() throws Exception {
        this.mock.perform(post("/db/users").content("{\"name\" : \"Goran\", \"userId\" : \"TEST\"}")).andDo(print()).andExpect(status().isOk())
                .andExpect(content().string(containsString("Göran")));

    }


*/

}
