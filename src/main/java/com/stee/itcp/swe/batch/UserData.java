package com.stee.itcp.swe.batch;

public class UserData {
    private final String username;
    private final String password;

    UserData(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
