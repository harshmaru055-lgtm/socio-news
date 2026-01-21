package com.nixo.rest;

public class UserDTO {
    public Integer userId;
    public String name;
    public String email;
    public String roleName;
    public String status;

    public UserDTO() {}

    public UserDTO(Integer userId, String name, String email, String roleName, String status) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.roleName = roleName;
        this.status = status;
    }
}
