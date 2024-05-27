package se.korgoran.runnertracking;

import org.json.JSONObject;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import se.korgoran.helper.Runner;

import java.io.IOException;



public class RunnerMessageWebsocketHandler extends TextWebSocketHandler {

    RunnerTracker tracker;
    String userID;
    WebSocketSession session;

    public RunnerMessageWebsocketHandler(RunnerTracker tracker)
    {
        this.tracker = tracker;
    }



    public void send(RunnerTrackingWebSocketMessage message) throws IOException {
        session.sendMessage(new TextMessage(message.getJSON().toString()));
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.session = session;
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        if(userID == null) {
            String textmsg = (String) message.getPayload();
            JSONObject json = new JSONObject(textmsg);
            String userID = json.getString("userID");
            String token = json.getString("auth_token");
            String check = tracker.verifyUser(userID);
            if (check == null || token == null || !tracker.verifyToken(token)) {
                session.close(CloseStatus.BAD_DATA);
            }
            this.userID = userID;

            tracker.registerConnection(this);
        }
    }

    @Override public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        tracker.removeConnection(this);
    }

    public WebSocketSession getSession() {
        return session;
    }

    public String getConnectedUserID() {
        return userID;
    }
}
