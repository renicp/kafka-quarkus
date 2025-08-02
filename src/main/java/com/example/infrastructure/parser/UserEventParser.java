package com.example.infrastructure.parser;

import com.example.domain.model.UserEvent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@ApplicationScoped
public class UserEventParser {

    private final ObjectMapper objectMapper;

    public UserEventParser() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    @SuppressWarnings("unchecked")
    public UserEvent parse(String eventJson) throws Exception {
        Map<String, Object> eventMap = objectMapper.readValue(eventJson, Map.class);
        UserEvent userEvent = new UserEvent();

        userEvent.setEventName((String) eventMap.get("eventName"));
        userEvent.setUserId((String) eventMap.get("userId"));
        userEvent.setCreatedBy((String) eventMap.get("createdBy"));
        userEvent.setUpdatedBy((String) eventMap.get("updatedBy"));

        String timestampStr = (String) eventMap.get("timestamp");
        if (timestampStr != null) {
            LocalDateTime timestamp = LocalDateTime.parse(
                    timestampStr.replace("Z", ""),
                    DateTimeFormatter.ISO_DATE_TIME
            );
            userEvent.setTimestamp(timestamp);
        }

        userEvent.setUserData((Map<String, Object>) eventMap.get("userData"));
        return userEvent;
    }
}
