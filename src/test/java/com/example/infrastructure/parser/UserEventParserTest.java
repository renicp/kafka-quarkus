package com.example.infrastructure.parser;

import com.example.domain.model.UserEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserEventParserTest {

    private UserEventParser parser;

    @BeforeEach
    void setUp() {
        parser = new UserEventParser();
    }

    @Test
    void shouldParseCreateEvent() throws Exception {
        String eventJson = """
            {
                "eventName": "create",
                "userId": null,
                "timestamp": "2024-12-01T10:00:00",
                "createdBy": "system",
                "userData": {
                    "name": "John Doe",
                    "email": "john.doe@example.com"
                }
            }
            """;

        UserEvent result = parser.parse(eventJson);

        assertEquals("create", result.getEventName());
        assertNull(result.getUserId());
        assertEquals("system", result.getCreatedBy());
        assertEquals(LocalDateTime.of(2024, 12, 1, 10, 0, 0), result.getTimestamp());
        assertEquals("John Doe", result.getUserData().get("name"));
        assertEquals("john.doe@example.com", result.getUserData().get("email"));
    }

    @Test
    void shouldParseUpdateEvent() throws Exception {
        String eventJson = """
            {
                "eventName": "update",
                "userId": "1",
                "timestamp": "2024-12-01T11:00:00",
                "updatedBy": "admin",
                "userData": {
                    "name": "John Smith",
                    "email": "john.smith@example.com"
                }
            }
            """;

        UserEvent result = parser.parse(eventJson);

        assertEquals("update", result.getEventName());
        assertEquals("1", result.getUserId());
        assertEquals("admin", result.getUpdatedBy());
        assertEquals(LocalDateTime.of(2024, 12, 1, 11, 0, 0), result.getTimestamp());
        assertEquals("John Smith", result.getUserData().get("name"));
        assertEquals("john.smith@example.com", result.getUserData().get("email"));
    }

    @Test
    void shouldParseDeleteEvent() throws Exception {
        String eventJson = """
            {
                "eventName": "delete",
                "userId": "1",
                "timestamp": "2024-12-01T12:00:00",
                "updatedBy": "admin"
            }
            """;

        UserEvent result = parser.parse(eventJson);

        assertEquals("delete", result.getEventName());
        assertEquals("1", result.getUserId());
        assertEquals("admin", result.getUpdatedBy());
        assertEquals(LocalDateTime.of(2024, 12, 1, 12, 0, 0), result.getTimestamp());
    }
}