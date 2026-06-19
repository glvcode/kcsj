package com.example.im.service;

import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class OnlineUserService {

    private final Map<String, WebSocketSession> onlineUsers = new ConcurrentHashMap<>();

    public void addUser(String username, WebSocketSession session) {
        onlineUsers.put(username, session);
    }

    public void removeUser(String username) {
        if (username != null) {
            onlineUsers.remove(username);
        }
    }

    public boolean isOnline(String username) {
        WebSocketSession session = onlineUsers.get(username);
        return session != null && session.isOpen();
    }

    public List<String> getOnlineUsers() {
        return new ArrayList<>(onlineUsers.keySet());
    }

    public void sendToUser(String username, String payload) throws IOException {
        WebSocketSession session = onlineUsers.get(username);
        if (session != null && session.isOpen()) {
            synchronized (session) {
                session.sendMessage(new TextMessage(payload));
            }
        }
    }

    public void broadcast(String payload) {
        for (Map.Entry<String, WebSocketSession> entry : onlineUsers.entrySet()) {
            WebSocketSession session = entry.getValue();
            if (session != null && session.isOpen()) {
                try {
                    synchronized (session) {
                        session.sendMessage(new TextMessage(payload));
                    }
                } catch (IOException ignored) {
                }
            }
        }
    }
}
