package com.example.im.websocket;

import com.example.im.dto.WsMessage;
import com.example.im.entity.Message;
import com.example.im.service.MessageService;
import com.example.im.service.OnlineUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final OnlineUserService onlineUserService;
    private final MessageService messageService;
    private final ObjectMapper objectMapper;

    @Autowired
    public ChatWebSocketHandler(OnlineUserService onlineUserService,
                                MessageService messageService,
                                ObjectMapper objectMapper) {
        this.onlineUserService = onlineUserService;
        this.messageService = messageService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String username = getUsername(session);
        if (!StringUtils.hasText(username)) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }
        session.getAttributes().put("username", username);
        onlineUserService.addUser(username, session);
        broadcastOnlineUsers();
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage textMessage) throws Exception {
        WsMessage wsMessage = objectMapper.readValue(textMessage.getPayload(), WsMessage.class);
        if ("PRIVATE".equals(wsMessage.getType())) {
            handlePrivateMessage(session, wsMessage);
            return;
        }
        if ("GROUP".equals(wsMessage.getType())) {
            handleGroupMessage(wsMessage);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        String username = getUsername(session);
        onlineUserService.removeUser(username);
        broadcastOnlineUsers();
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        String username = getUsername(session);
        onlineUserService.removeUser(username);
        if (session.isOpen()) {
            session.close(CloseStatus.SERVER_ERROR);
        }
        broadcastOnlineUsers();
    }

    private void handlePrivateMessage(WebSocketSession session, WsMessage wsMessage) throws IOException {
        Message saved = messageService.savePrivateMessage(wsMessage);
        WsMessage outgoing = messageService.toWsMessage(saved);
        String payload = objectMapper.writeValueAsString(outgoing);
        if (onlineUserService.isOnline(wsMessage.getReceiver())) {
            onlineUserService.sendToUser(wsMessage.getReceiver(), payload);
        } else {
            sendError(session, "对方当前离线，消息已保存");
        }
    }

    private void handleGroupMessage(WsMessage wsMessage) throws IOException {
        Message saved = messageService.saveGroupMessage(wsMessage);
        WsMessage outgoing = messageService.toWsMessage(saved);
        String payload = objectMapper.writeValueAsString(outgoing);
        onlineUserService.broadcast(payload);
    }

    private void sendError(WebSocketSession session, String content) throws IOException {
        WsMessage error = new WsMessage();
        error.setType("ERROR");
        error.setContent(content);
        synchronized (session) {
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(error)));
        }
    }

    private void broadcastOnlineUsers() throws IOException {
        WsMessage online = new WsMessage();
        online.setType("ONLINE_USERS");
        List<String> users = onlineUserService.getOnlineUsers();
        online.setUsers(users);
        online.setCreateTime(FORMATTER.format(java.time.LocalDateTime.now()));
        onlineUserService.broadcast(objectMapper.writeValueAsString(online));
    }

    private String getUsername(WebSocketSession session) {
        Object cached = session.getAttributes().get("username");
        if (cached instanceof String username && StringUtils.hasText(username)) {
            return username;
        }
        String query = session.getUri() == null ? null : session.getUri().toString();
        if (!StringUtils.hasText(query)) {
            return null;
        }
        return UriComponentsBuilder.fromUriString(query).build().getQueryParams().getFirst("username");
    }
}
