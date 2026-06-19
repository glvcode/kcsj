package com.example.imclient.net;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;

public class WebSocketClientManager extends WebSocketClient {

    public interface Listener {
        void onOpen();

        void onMessage(String text);

        void onClose(String reason);

        void onError(String message);
    }

    private final Listener listener;

    public WebSocketClientManager(String wsUrl, Listener listener) {
        super(URI.create(wsUrl));
        this.listener = listener;
    }

    @Override
    public void onOpen(ServerHandshake handshakedata) {
        listener.onOpen();
    }

    @Override
    public void onMessage(String message) {
        listener.onMessage(message);
    }

    @Override
    public void onClose(int code, String reason, boolean remote) {
        listener.onClose(reason == null || reason.isBlank() ? "\u8fde\u63a5\u5df2\u5173\u95ed" : reason);
    }

    @Override
    public void onError(Exception ex) {
        listener.onError(ex == null ? "WebSocket \u51fa\u9519" : ex.getMessage());
    }
}
