package se.korgoran.auth;

import org.json.JSONObject;
import org.mockserver.integration.ClientAndServer;
import org.mockserver.client.MockServerClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.test.context.ActiveProfiles;

import static org.mockserver.matchers.Times.exactly;
import static org.mockserver.model.HttpRequest.request;
import static org.mockserver.model.HttpResponse.response;

public class MockServerConfig {
    private static final Integer MOCK_SERVER_PORT = 1080;
    private final ClientAndServer clientAndServer;
    private final MockServerClient mockServerClient = new MockServerClient("localhost", MOCK_SERVER_PORT);

    MockServerConfig() {
        this.clientAndServer = ClientAndServer.startClientAndServer(MOCK_SERVER_PORT);
    }

    public void registerAuthTokenEndPoint() {

        String validTokenPath = "/VALID_TOKEN";

        JSONObject body = new JSONObject();
        body.put("aud", "123"); // This should be the same as korgoranClientId
        body.put("sub", "1234567890"); // This can be set to any value as long as the sub id is present
        body.put("email", "test@korgoran.se");

        mockServerClient
                .when(
                        request()
                                .withMethod("GET")
                                .withPath(validTokenPath),
                        exactly(1)
                )
                .respond(
                        response()
                                .withStatusCode(200)
                                .withBody(body.toString())

                );
    }

    public void stopServer() {
        clientAndServer.stop();
    }

}
