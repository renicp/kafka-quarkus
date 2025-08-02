package com.example.domain.port;

import com.example.infrastructure.database.UserEntity;
import java.util.List;

public interface UserEventOutputPort {
    void createUser(String name, String email, String createdBy);
    void updateUser(Long userId, String name, String email, String updatedBy);
    void deleteUser(Long userId, String updatedBy);
    List<UserEntity> findAllUsers();
}