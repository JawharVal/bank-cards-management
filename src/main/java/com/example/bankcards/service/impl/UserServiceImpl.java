package com.example.bankcards.service.impl;


import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.BusinessException;
import com.example.bankcards.exception.NotFoundException;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public User createUser(String username, String rawPassword, boolean admin) {
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(rawPassword))
                .role(admin ? Role.ROLE_ADMIN : Role.ROLE_USER)
                .build();
        return userRepository.save(user);
    }
    @Override
    public void changeRole(Long userId, String role) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));

        Role newRole;
        try {
            newRole = Role.valueOf(role.toUpperCase()); // "ROLE_ADMIN" / "ROLE_USER"
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("Invalid role: " + role);
        }

        user.setRole(newRole);
        userRepository.save(user);
    }
    @Override
    public User getById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
