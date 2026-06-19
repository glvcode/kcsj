package com.example.imclient.model;

public class FriendInfo {

    private String username;
    private String nickname;
    private String remark;
    private boolean online;
    private long unreadCount;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public long getUnreadCount() {
        return unreadCount;
    }

    public void setUnreadCount(long unreadCount) {
        this.unreadCount = unreadCount;
    }

    public String getDisplayName() {
        return remark != null && !remark.isBlank() ? remark : nickname;
    }

    @Override
    public String toString() {
        String status = online ? "\u5728\u7ebf" : "\u79bb\u7ebf";
        String unread = unreadCount > 0 ? " \u672a\u8bfb:" + unreadCount : "";
        return getDisplayName() + " (" + username + ") [" + status + "]" + unread;
    }
}
