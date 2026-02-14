package com.stee.itcp.swe.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.ZonedDateTime;

@Entity
@Table(name = "SESSION")
public class Session {

    @Id
    private String id;
    private String name;
    private String restaurantChosen;
    private String firstSubmissionUser;
    private ZonedDateTime createdDate;
    private String createdBy;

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

    public String getRestaurantChosen() {
        return restaurantChosen;
    }

    public void setRestaurantChosen(String restaurantChosen) {
        this.restaurantChosen = restaurantChosen;
    }

    public String getFirstSubmissionUser() {
        return firstSubmissionUser;
    }

    public void setFirstSubmissionUser(String firstSubmissionUser) {
        this.firstSubmissionUser = firstSubmissionUser;
    }
}
