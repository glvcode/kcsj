package com.example.im.service;

import com.example.im.dto.WsMessage;
import com.example.im.entity.Message;
import com.example.im.mapper.MessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class MessageService {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final MessageMapper messageMapper;

    @Autowired
    public MessageService(MessageMapper messageMapper) {
        this.messageMapper = messageMapper;
    }

    public Message savePrivateMessage(WsMessage wsMessage) {
        Message message = new Message();
        message.setSender(wsMessage.getSender());
        message.setReceiver(wsMessage.getReceiver());
        message.setType("PRIVATE");
        message.setContent(wsMessage.getContent());
        message.setIsRead(0);
        messageMapper.insert(message);
        return message;
    }

    public Message saveGroupMessage(WsMessage wsMessage) {
        Message message = new Message();
        message.setSender(wsMessage.getSender());
        message.setReceiver("ALL");
        message.setType("GROUP");
        message.setContent(wsMessage.getContent());
        message.setIsRead(1);
        messageMapper.insert(message);
        return message;
    }

    public List<Message> getPrivateHistory(String user1, String user2) {
        return messageMapper.findPrivateHistory(user1, user2);
    }

    public List<Message> getGroupHistory() {
        return messageMapper.findGroupHistory();
    }

    public int markPrivateRead(String currentUser, String friendUsername) {
        return messageMapper.markPrivateRead(currentUser, friendUsername);
    }

    public long countUnread(String currentUser, String friendUsername) {
        return messageMapper.countUnread(currentUser, friendUsername);
    }

    public WsMessage toWsMessage(Message message) {
        WsMessage wsMessage = new WsMessage();
        wsMessage.setType(message.getType());
        wsMessage.setSender(message.getSender());
        wsMessage.setReceiver(message.getReceiver());
        wsMessage.setContent(message.getContent());
        wsMessage.setRead(message.getIsRead() != null && message.getIsRead() == 1);
        LocalDateTime createTime = message.getCreateTime();
        if (createTime != null) {
            wsMessage.setCreateTime(createTime.format(FORMATTER));
        }
        return wsMessage;
    }
}
