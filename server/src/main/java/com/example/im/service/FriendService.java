package com.example.im.service;

import com.example.im.dto.FriendDTO;
import com.example.im.entity.Friendship;
import com.example.im.entity.User;
import com.example.im.mapper.FriendshipMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FriendService {

    private final FriendshipMapper friendshipMapper;
    private final UserService userService;
    private final OnlineUserService onlineUserService;
    private final MessageService messageService;

    @Autowired
    public FriendService(FriendshipMapper friendshipMapper,
                         UserService userService,
                         OnlineUserService onlineUserService,
                         MessageService messageService) {
        this.friendshipMapper = friendshipMapper;
        this.userService = userService;
        this.onlineUserService = onlineUserService;
        this.messageService = messageService;
    }

    public List<FriendDTO> listFriends(String username) {
        List<Friendship> friendships = friendshipMapper.findByUsername(username);
        List<FriendDTO> result = new ArrayList<>();
        for (Friendship friendship : friendships) {
            User friend = userService.findByUsername(friendship.getFriendUsername());
            if (friend == null) {
                continue;
            }
            FriendDTO dto = new FriendDTO();
            dto.setUsername(friend.getUsername());
            dto.setNickname(friend.getNickname());
            dto.setRemark(friendship.getRemark());
            dto.setOnline(onlineUserService.isOnline(friend.getUsername()));
            dto.setUnreadCount(messageService.countUnread(username, friend.getUsername()));
            result.add(dto);
        }
        return result;
    }

    public String addFriend(String username, String friendUsername) {
        if (username.equals(friendUsername)) {
            return "不能添加自己为好友";
        }
        User friend = userService.findByUsername(friendUsername);
        if (friend == null) {
            return "好友用户不存在";
        }
        ensureRelation(username, friendUsername, friend.getNickname());
        User current = userService.findByUsername(username);
        ensureRelation(friendUsername, username, current == null ? username : current.getNickname());
        return "添加好友成功";
    }

    private void ensureRelation(String username, String friendUsername, String remark) {
        if (friendshipMapper.countRelation(username, friendUsername) > 0) {
            return;
        }
        Friendship friendship = new Friendship();
        friendship.setUsername(username);
        friendship.setFriendUsername(friendUsername);
        friendship.setRemark(remark);
        friendshipMapper.insert(friendship);
    }
}
