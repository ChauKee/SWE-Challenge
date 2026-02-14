package com.stee.itcp.swe.models;

public class UserDTO {

    private String id;
    private String name;
    private String jwt;
    private String invitedOn;
    private boolean isGuest;
    private boolean canCreateSession;
    private String invitationToken;
    private String sessionId;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getJwt() {
        return jwt;
    }

    public void setJwt(String jwt) {
        this.jwt = jwt;
    }

    public String getInvitedOn() {
        return invitedOn;
    }

    public void setInvitedOn(String invitedOn) {
        this.invitedOn = invitedOn;
    }

    public boolean getIsGuest() {
        return isGuest;
    }

    public void setIsGuest(boolean isGuest) {
        this.isGuest = isGuest;
    }

    public boolean isCanCreateSession() {
        return canCreateSession;
    }

    public void setCanCreateSession(boolean canCreateSession) {
        this.canCreateSession = canCreateSession;
    }

    public String getInvitationToken() {
        return invitationToken;
    }

    public void setInvitationToken(String invitationToken) {
        this.invitationToken = invitationToken;
    }


    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }
}
