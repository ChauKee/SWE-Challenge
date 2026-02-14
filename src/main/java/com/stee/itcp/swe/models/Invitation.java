package com.stee.itcp.swe.models;

import java.util.List;

public class Invitation {

    private String sessionId;
    private List<String> userIds;
    private String guestName;

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getSessionId() {
        return sessionId;
    }

    public List<String> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<String> userIds) {
        this.userIds = userIds;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
