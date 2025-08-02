package com.example.infrastructure.database;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class UserEntity extends PanacheEntity {

    @Column(name = "name")
    public String name;

    @Column(name = "email", unique = true)
    public String email;

    @Column(name = "created_by")
    public String createdBy;

    @Column(name = "created_at")
    public LocalDateTime createdAt;

    @Column(name = "updated_by")
    public String updatedBy;

    @Column(name = "updated_at")
    public LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    public LocalDateTime deletedAt; 
}