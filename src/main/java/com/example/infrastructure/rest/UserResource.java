package com.example.infrastructure.rest;

import com.example.domain.port.UserEventOutputPort;
import com.example.infrastructure.database.UserEntity;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/users")
public class UserResource {

    @Inject
    UserEventOutputPort userEventOutputPort;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public List<UserEntity> getAllUsers() {
        return userEventOutputPort.findAllUsers();
    }
}