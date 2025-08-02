package com.example.domain.port;

public interface UserEventInputPort {
    void processUserEvent(String eventJson);
}