package com.stee.itcp.swe.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.ZonedDateTime;

@Entity
@Table(name = "WORKER")
public class User {

    @Id
  //  @Column(name = "ID")
    private String id;
  //  @Column(name = "NAME")
    private String name;
  //  @Column(name = "PASSWORD")
    private String password;
  //  @Column(name = "AUTHORITIES")
    private String authorities;
  //  @Column(name = "CREATED_DATE")
    private ZonedDateTime createdDate;
   // @Column(name = "CREATED_BY")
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

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getAuthorities() {
        return authorities;
    }

    public ZonedDateTime getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(ZonedDateTime createdDate) {
        this.createdDate = createdDate;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public void setAuthorities(String authorities) {
        this.authorities = authorities;
    }
}
