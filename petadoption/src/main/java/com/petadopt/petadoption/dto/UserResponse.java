package com.petadopt.petadoption.dto;

import com.petadopt.petadoption.enums.Role;

// React ko sirf ye data jayega. Password kabhi nahi bheja jata.
public class UserResponse {

    private Long id;
    private String username;
    private String email;
    private String mobile;
    private String address;
    private Role role;

    public UserResponse(Long id, String username, String email,
                        String mobile, String address, Role role) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.mobile = mobile;
        this.address = address;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getMobile() {
        return mobile;
    }

    public String getAddress() {
        return address;
    }

    public Role getRole() {
        return role;
    }
}