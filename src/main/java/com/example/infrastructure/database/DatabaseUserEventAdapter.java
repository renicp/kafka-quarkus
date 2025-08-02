package com.example.infrastructure.database;

import com.example.domain.port.UserEventOutputPort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class DatabaseUserEventAdapter implements UserEventOutputPort {

    private static final Logger LOG = Logger.getLogger(DatabaseUserEventAdapter.class);

    @Override
    @Transactional
    public void createUser(String name, String email, String createdBy) {
        try {
            UserEntity user = new UserEntity();
            user.name = name;
            user.email = email;
            user.createdBy = createdBy;
            user.updatedBy = createdBy;
            user.createdAt = LocalDateTime.now();
            user.updatedAt = LocalDateTime.now();
            user.persist();
            LOG.infof("Created user: %s with ID: %s", email, user.id);
        } catch (Exception e) {
            LOG.errorf("Failed to create user %s: %s", email, e.getMessage());
            throw new RuntimeException("Failed to create user", e);
        }
    }

    @Override
    @Transactional
    public void updateUser(Long userId, String name, String email, String updatedBy) {
        try {
            UserEntity user = UserEntity.findById(userId);
            if (user == null || user.deletedAt != null) {
                throw new RuntimeException("User not found or already deleted: " + userId);
            }
            
            user.name = name;
            user.email = email;
            user.updatedBy = updatedBy;
            user.updatedAt = LocalDateTime.now();
            user.persist();
            LOG.infof("Updated user ID: %s", userId);
        } catch (Exception e) {
            LOG.errorf("Failed to update user %s: %s", userId, e.getMessage());
            throw new RuntimeException("Failed to update user", e);
        }
    }

    @Override
    @Transactional
    public void deleteUser(Long userId, String updatedBy) {
        try {
            UserEntity user = UserEntity.findById(userId);
            if (user == null || user.deletedAt != null) {
                throw new RuntimeException("User not found or already deleted: " + userId);
            }
            
            user.updatedBy = updatedBy;
            user.updatedAt = LocalDateTime.now();
            user.deletedAt = LocalDateTime.now(); 
            user.persist();
            LOG.infof("Soft deleted user ID: %s", userId);
        } catch (Exception e) {
            LOG.errorf("Failed to delete user %s: %s", userId, e.getMessage());
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    @Override
    public List<UserEntity> findAllUsers() {
        return UserEntity.list("deletedAt is null"); 
    }
}