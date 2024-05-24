package se.korgoran.runnertracking;

import org.json.JSONObject;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;



public class RunnerMessageWebsocketHandler extends TextWebSocketHandler {

    RunnerTracker tracker;
    String userID;
    WebSocketSession session;

    public RunnerMessageWebsocketHandler(RunnerTracker tracker)
    {
        this.tracker = tracker;
    }
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.session = session;

    }

    public void send(String message) throws IOException {
        session.sendMessage(new TextMessage(message));
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        if(userID == null) {
            String textmsg = (String) message.getPayload();
            JSONObject json = new JSONObject(textmsg);
            String token = json.getString("userID");
            String userID = tracker.verifyUser(token);
            if (userID == null) {
                session.close(CloseStatus.BAD_DATA);
            }
            this.userID = userID;
            Integer runnerID = Integer.parseInt(json.getString("runnerID"));
        }
    }

    public WebSocketSession getSession() {
        return session;
    }

    public String getConnectedUserID() {
        return userID;
    }
}
