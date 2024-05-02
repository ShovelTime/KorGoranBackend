package se.korgoran.auth;

import org.json.JSONObject;
import org.mockito.Mock;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.client.MockServerClient;
import org.mockserver.verify.VerificationTimes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.ActiveProfiles;

import java.util.concurrent.TimeUnit;

import static org.mockserver.matchers.Times.exactly;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

@ActiveProfiles("test")
public class MockServerConfig {
    private static final Integer MOCK_SERVER_PORT = 1080;
    private final ClientAndServer clientAndServer;
    private final MockServerClient mockServerClient = new MockServerClient("localhost", MOCK_SERVER_PORT);

    @Value("${korgoranClientId}") //Can get it to work with @Value annotation
    private String korgoranClientId;

    MockServerConfig() {
        this.clientAndServer = ClientAndServer.startClientAndServer(MOCK_SERVER_PORT);
    }

    public void registerAuthTokenEndPoint() {

        JSONObject body = new JSONObject();
        body.put("aud", "123");
        body.put("sub", "1234567890");
        body.put("email", "test@korgoran.se");

        mockServerClient
                .when(
                        request()
                                .withMethod("GET")
                                .withPath("/VALID_TOKEN"),
                        exactly(1)
                )
                .respond(
                        response()
                                .withStatusCode(200)
                                .withBody(body.toString())

                );
    }

//    public void verifyHelloWorldEndpoint() {
//        mockServerClient.verify(
//                request()
//                        .withMethod("GET")
//                        .withPath("/api/helloWorld"),
//                VerificationTimes.exactly(1)
//        );
//    }

    public void stopServer() {
        clientAndServer.stop();
    }

}
