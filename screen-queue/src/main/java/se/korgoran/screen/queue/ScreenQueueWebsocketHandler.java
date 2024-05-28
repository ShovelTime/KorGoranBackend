package se.korgoran.screen.queue;

import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import se.korgoran.helper.DBPicture;

import java.io.IOException;
import java.util.Base64;

@EntityScan(basePackages = "se.korgoran.helper")
public class ScreenQueueWebsocketHandler extends TextWebSocketHandler {

    private ScreenManager manager;
    private WebSocketSession webSocketSession;
    private ImageSelector checkpointManager = null;
    private int checkpointID = -1;

    public ScreenQueueWebsocketHandler(ScreenManager manager) {
        this.manager = manager;
    }

    public synchronized boolean send(DBPicture picture) throws IOException {
        if (webSocketSession == null) throw new IOException("Websocket session is unavailable!");
        if (!webSocketSession.isOpen()) throw new IOException("Websocket connection is not open!");
        String res = "data:" + picture.getImageType() + ";base64," + Base64.getEncoder().encodeToString(picture.getImageData());
        TextMessage msg = new TextMessage(res.getBytes());
        webSocketSession.sendMessage(msg);

        return true;

    }

    public synchronized boolean registerCheckpointID(int checkpoint) {
        if (checkpoint < 0)
        {
            return false;
        }
        checkpointID = checkpoint;
        return true;
    }

    @Override
    public synchronized void afterConnectionEstablished(WebSocketSession session) throws Exception {
        this.webSocketSession = session;
        System.out.println("WS Connection established");

    }

    @Override
    public synchronized void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {

        int num = Integer.parseInt((String) message.getPayload());
        int oldCheckpointID = checkpointID;
        if(!registerCheckpointID(num)) return; //dont allow it to set a negative checkpoint number.
        if (oldCheckpointID < 0) {
            checkpointManager = manager.registerScreenConnection(this, num);
        }
        else {
            if(checkpointID != oldCheckpointID)
            {
                checkpointManager = manager.swapCheckpointRegistration(this, oldCheckpointID, checkpointID);
            }
        }
        //this.send(manager.getLatestPicture());

    }

    public synchronized int getCheckpointID() {
        return checkpointID;
    }

    public synchronized ScreenManager getManager() {
        return manager;
    }

    @Override
    public synchronized void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {

    }

    @Override
    public synchronized void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        manager.removeScreen(this, checkpointID);
    }

    @Override
    protected synchronized void handlePongMessage(WebSocketSession session, PongMessage pongMessage) throws Exception {
        super.handlePongMessage(session, pongMessage);
    }


    @Override
    public synchronized boolean supportsPartialMessages() {
        return false;
    }
}
