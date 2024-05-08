package com.screen.queue;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.PerConnectionWebSocketHandler;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Base64;

public class ScreenQueueWebsocketHandler extends TextWebSocketHandler {

    private ScreenManager manager;
    private WebSocketSession webSocketSession;
    private int screenID = -1;
    private int checkpointID = -1;

    public ScreenQueueWebsocketHandler(ScreenManager manager) {
        this.manager = manager;
    }

    public boolean send(DBPicture picture) throws IOException
    {
        if(webSocketSession == null) throw new IOException("Websocket session is unavailable!");
        if(!webSocketSession.isOpen()) throw new IOException("Websocket connection is not open!");
        String res =  "data:" + picture.getImageType() + ";base64," + Base64.getEncoder().encodeToString(picture.getImageData());
        TextMessage msg = new TextMessage(res.getBytes());
        webSocketSession.sendMessage(msg);
        return true;

    }

    public boolean registerCheckpointID(int checkpoint)
    {
        checkpointID = checkpoint;
        return true;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.webSocketSession = session;
        System.out.println("WS Connection established");

    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {

        int num =  Integer.parseInt((String) message.getPayload());

        if(num < 0) return; // no negative numbers >:(
        if(checkpointID < 0)
        {
            screenID = manager.registerScreenConnection(this, num);
        }
        else
        {
            manager.swapCheckpointRegistration(this, checkpointID, num);
        }
        checkpointID = num;
        DBPicture result = manager.getImageFromDatabase(new DBPicture(67));
        this.send(result);

    }

    public int getCheckpointID() {
        return checkpointID;
    }

    public int getScreenID() {
        return screenID;
    }

    public ScreenManager getManager() {
        return manager;
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {

    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        manager.removeScreen(this, checkpointID);
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }
}
