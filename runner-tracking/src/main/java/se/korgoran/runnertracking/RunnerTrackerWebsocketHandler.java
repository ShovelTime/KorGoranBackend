package se.korgoran.runnertracking;

import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

public class RunnerTrackerWebsocketHandler extends TextWebSocketHandler {

    private RunnerTracker tracker;


    public RunnerTrackerWebsocketHandler(RunnerTracker tracker)
    {
        this.tracker = tracker;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception
    {

    }
}
