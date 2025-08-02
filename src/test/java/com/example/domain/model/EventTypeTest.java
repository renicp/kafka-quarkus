package com.example.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EventTypeTest {

    @Test
    void shouldReturnCorrectEventTypeFromName() {
        assertEquals(EventType.CREATE, EventType.fromName("create"));
        assertEquals(EventType.UPDATE, EventType.fromName("update"));
        assertEquals(EventType.DELETE, EventType.fromName("delete"));
    }

    @Test
    void shouldBeCaseInsensitive() {
        assertEquals(EventType.CREATE, EventType.fromName("CREATE"));
        assertEquals(EventType.UPDATE, EventType.fromName("Update"));
        assertEquals(EventType.DELETE, EventType.fromName("DELETE"));
    }

    @Test
    void shouldReturnUnknownForInvalidNames() {
        assertEquals(EventType.UNKNOWN, EventType.fromName("invalid"));
        assertEquals(EventType.UNKNOWN, EventType.fromName(""));
        assertEquals(EventType.UNKNOWN, EventType.fromName(null));
    }
}