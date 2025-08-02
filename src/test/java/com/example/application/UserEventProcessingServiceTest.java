package com.example.application;

import com.example.domain.port.UserEventOutputPort;
import com.example.infrastructure.parser.UserEventParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserEventProcessingServiceTest {

    @Mock
    private UserEventOutputPort userEventOutputPort;

    @Mock
    private UserEventParser eventParser;

    private UserEventProcessingService userEventProcessingService;

    @BeforeEach
    void setUp() throws Exception {
        MockitoAnnotations.openMocks(this);
        userEventProcessingService = new UserEventProcessingService();
        
        Field outputPortField = UserEventProcessingService.class.getDeclaredField("userEventOutputPort");
        outputPortField.setAccessible(true);
        outputPortField.set(userEventProcessingService, userEventOutputPort);
        
        Field parserField = UserEventProcessingService.class.getDeclaredField("eventParser");
        parserField.setAccessible(true);
        parserField.set(userEventProcessingService, eventParser);
    }

    @Test
    void shouldCreateUser() throws Exception {
        String createEventJson = """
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

        com.example.domain.model.UserEvent userEvent = new com.example.domain.model.UserEvent();
        userEvent.setEventName("create");
        userEvent.setCreatedBy("system");
        userEvent.setUserData(java.util.Map.of("name", "John Doe", "email", "john.doe@example.com"));
        
        when(eventParser.parse(createEventJson)).thenReturn(userEvent);

        userEventProcessingService.processUserEvent(createEventJson);

        verify(eventParser).parse(createEventJson);
        verify(userEventOutputPort).createUser("John Doe", "john.doe@example.com", "system");
    }

    @Test
    void shouldUpdateUser() throws Exception {
        String updateEventJson = """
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

        com.example.domain.model.UserEvent userEvent = new com.example.domain.model.UserEvent();
        userEvent.setEventName("update");
        userEvent.setUserId("1");
        userEvent.setUpdatedBy("admin");
        userEvent.setUserData(java.util.Map.of("name", "John Smith", "email", "john.smith@example.com"));
        
        when(eventParser.parse(updateEventJson)).thenReturn(userEvent);

        userEventProcessingService.processUserEvent(updateEventJson);

        verify(eventParser).parse(updateEventJson);
        verify(userEventOutputPort).updateUser(1L, "John Smith", "john.smith@example.com", "admin");
    }

    @Test
    void shouldDeleteUser() throws Exception {
        String deleteEventJson = """
            {
                "eventName": "delete",
                "userId": "1",
                "timestamp": "2024-12-01T12:00:00",
                "updatedBy": "admin"
            }
            """;

        com.example.domain.model.UserEvent userEvent = new com.example.domain.model.UserEvent();
        userEvent.setEventName("delete");
        userEvent.setUserId("1");
        userEvent.setUpdatedBy("admin");
        
        when(eventParser.parse(deleteEventJson)).thenReturn(userEvent);

        userEventProcessingService.processUserEvent(deleteEventJson);

        verify(eventParser).parse(deleteEventJson);
        verify(userEventOutputPort).deleteUser(1L, "admin");
    }

    @Test
    void shouldHandleInvalidEventName() throws Exception {
        String invalidEventJson = """
            {
                "eventName": "invalid",
                "userId": "1",
                "timestamp": "2024-12-01T10:00:00"
            }
            """;

        com.example.domain.model.UserEvent userEvent = new com.example.domain.model.UserEvent();
        userEvent.setEventName("invalid");
        userEvent.setUserId("1");
        
        when(eventParser.parse(invalidEventJson)).thenReturn(userEvent);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            userEventProcessingService.processUserEvent(invalidEventJson);
        });
        
        assertTrue(exception.getMessage().contains("User event processing failed"));
        verify(eventParser).parse(invalidEventJson);
        verify(userEventOutputPort, never()).createUser(anyString(), anyString(), anyString());
        verify(userEventOutputPort, never()).updateUser(anyLong(), anyString(), anyString(), anyString());
        verify(userEventOutputPort, never()).deleteUser(anyLong(), anyString());
    }
}