package com.example.bankcards.service;


import com.example.bankcards.entity.User;

public interface UserService {
    User createUser(String username, String rawPassword, boolean admin);
    User getById(Long id);

    void changeRole(Long userId, String role);
}
