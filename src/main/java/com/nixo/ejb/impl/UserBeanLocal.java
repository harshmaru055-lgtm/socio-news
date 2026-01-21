package com.nixo.ejb.impl;

import com.nixo.entity.Users;
import java.util.List;
import jakarta.ejb.Local;

@Local
public interface UserBeanLocal {
    Users register(String name, String email, String password);
    Users login(String email, String password);
    Users findById(int id);
    Users findByEmail(String email);
    List<Users> getAllUsers();
    void changeStatus(int userId, String status); // active/inactive
    void setUserRole(int userId, int roleId);
}
