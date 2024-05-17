package se.korgoran.db;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.json.JacksonTester;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;





import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.BDDMockito.given;

//https://thepracticaldeveloper.com/guide-spring-boot-controller-tests/ standalone code example

@RunWith(MockitoJUnitRunner.class)
@ExtendWith(MockitoExtension.class)
class DatabaseControllerTest {

    private MockMvc mvc;
    @Mock
    private UserRepository usrRepoMock;
    @Spy
    private UserModelAssembler userModelAssembler;

    @InjectMocks
    private DatabaseController dbControllerMock;

    private JacksonTester<User> jsonUser;

    private static final User USER = new User("abc123", "Bullen");

    @BeforeEach
    public void setup(){

        JacksonTester.initFields(this, new ObjectMapper());
        mvc = MockMvcBuilders.standaloneSetup(dbControllerMock)
                .setControllerAdvice(new IdNotFoundAdvice(), new NoFoundFollowAdvice())
                .build();
    }


    @Test
    public void canRetrieveByIdWhenExists() throws Exception {
        // given
        given(usrRepoMock.findById("abc123"))
                .willReturn(Optional.of(new User("abc123", "First User")));


        // when
        MockHttpServletResponse response = mvc.perform(
                        get("/db/users/abc123")
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();


        // then
        assertThat(response.getStatus()).isEqualTo(HttpStatus.OK.value());
        //Kind of weak assertation, but works for now
        assertThat(response.getContentAsString()).contains("\"userId\":\"abc123\",\"name\":\"First User\"");

    }

    @Test
    public void canRetrieveByIDWhenNotExists() throws Exception {
        given(usrRepoMock.findById("abc123"))
                .willThrow(new IdNotFoundException("abc123"));

        MockHttpServletResponse response = mvc.perform(
                        get("/db/users/abc123")
                                .accept(MediaType.APPLICATION_JSON))
                .andReturn().getResponse();


        assertThat(response.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(response.getContentAsString()).isEqualTo("Could not find ID abc123");
    }

    @Test
    public void canCreateNewUser() throws Exception {
        given(usrRepoMock.save(USER)).willReturn(USER);

        String json = jsonUser.write(USER).getJson();
        System.out.println(json);

        MockHttpServletResponse response = mvc.perform(
                post("/db/users").contentType(MediaType.APPLICATION_JSON).content(json
                    )).andReturn().getResponse();

        assertThat(response.getStatus()).isEqualTo(HttpStatus.CREATED.value());
        System.out.println(response.getContentAsString());
    }

    @Test
    void addNewUser() {
    }

    @Test
    void getAllUsers() {
    }

    @Test
    void findUserByID() {
    }

    @Test
    void deleteUser() {
    }

    @Test
    void updateUser() {
    }

    @Test
    void addNewRunner() {
    }

    @Test
    void getAllRunners() {
    }

    @Test
    void findRunnerByID() {
    }

    @Test
    void updateRunnerOwnName() {
    }

    @Test
    void addRunnerToUser() {
    }

    @Test
    void getFollowedRunner() {
    }

    @Test
    void getRunnersFollowedByUser() {
    }

    @Test
    void getUsersFollowingRunner() {
    }

    @Test
    void deleteFollow() {
    }
}