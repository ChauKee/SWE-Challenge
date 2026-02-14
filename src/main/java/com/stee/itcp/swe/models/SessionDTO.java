package com.stee.itcp.swe.models;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SessionDTO {

    private String id;
    private String name;
    private String createdBy;
    private ZonedDateTime createdDate;
    private RestaurantDTO restaurantChosen;
    private RestaurantDTO restaurantSubmitted;
    private String firstSubmissionUser;
    private List<UserDTO> invitedUsers = new ArrayList<>();
    private boolean canInviteUser;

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

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public ZonedDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(ZonedDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public RestaurantDTO getRestaurantChosen() {
        return restaurantChosen;
    }

    public void setRestaurantChosen(RestaurantDTO restaurantChosen) {
        this.restaurantChosen = restaurantChosen;
    }

    public String getFirstSubmissionUser() {
        return firstSubmissionUser;
    }

    public RestaurantDTO getRestaurantSubmitted() {
        return restaurantSubmitted;
    }

    public void setRestaurantSubmitted(RestaurantDTO restaurantSubmitted) {
        this.restaurantSubmitted = restaurantSubmitted;
    }

    public void setFirstSubmissionUser(String firstSubmissionUser) {
        this.firstSubmissionUser = firstSubmissionUser;
    }

    public void setInvitedUsers(List<UserDTO> invitedUsers) {
        this.invitedUsers = invitedUsers;
    }

    public List<UserDTO> getInvitedUsers() {
        return invitedUsers;
    }

    public boolean isCanInviteUser() {
        return canInviteUser;
    }

    public void setCanInviteUser(boolean canInviteUser) {
        this.canInviteUser = canInviteUser;
    }
}
