package se.korgoran.runnertracking;

import org.json.JSONObject;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.handler.TextWebSocketHandler;


@Configuration
@EnableWebSocket
public class RunnerMessageWebsocketHandler extends TextWebSocketHandler {

    RunnerTracker tracker;
    WebSocketSession session;

    public RunnerMessageWebsocketHandler(RunnerTracker tracker)
    {
        this.tracker = tracker;
    }
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.session = session;

    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        String textmsg = (String) message.getPayload();
        JSONObject json = new JSONObject(textmsg);
        String token = json.getString("token");
        String userID = tracker.verifyUser(token);
        if(userID == null) {
            session.close(CloseStatus.BAD_DATA);
        }
        json.getString("runnerID");
    }

    public WebSocketSession getSession() {
        return session;
    }
}
