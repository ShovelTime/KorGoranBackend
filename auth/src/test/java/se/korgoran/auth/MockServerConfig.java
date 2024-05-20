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
        JSONObject body = new JSONObject();
        body.put("isValid", false);

        JSONObject request = new JSONObject();
        request.put("JWT", "INVALID_TOKEN");

        mockServerClient
                .when(
                        request()
                                .withMethod("GET")
                                .withPath("/user/INVALID_TOKEN")
                                .withBody(request.toString()),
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
