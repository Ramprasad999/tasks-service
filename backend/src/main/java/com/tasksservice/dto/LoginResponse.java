package com.tasksservice.dto;

import com.tasksservice.entity.Role;

public class LoginResponse {

    private Long id;
    private String name;
    private String username;
    private Role role;
    private String token;

    public LoginResponse(Long id, String name, String username, Role role, String token) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.role = role;
        this.token = token;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public Role getRole() {
        return role;
    }

    public String getToken() {
        return token;
    }
}
