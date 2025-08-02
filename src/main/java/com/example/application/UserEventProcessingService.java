package com.example.application;

import com.example.domain.model.UserEvent;
import com.example.domain.port.UserEventInputPort;
import com.example.domain.port.UserEventOutputPort;
import com.example.domain.model.EventType;
import com.example.infrastructure.parser.UserEventParser;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

@ApplicationScoped
public class UserEventProcessingService implements UserEventInputPort {

    private static final Logger LOG = Logger.getLogger(UserEventProcessingService.class);

    @Inject
    UserEventOutputPort userEventOutputPort;

    @Inject
    UserEventParser eventParser;

    @Override
    @Transactional
    public void processUserEvent(String eventJson) {
        try {
            UserEvent userEvent = eventParser.parse(eventJson);

            EventType eventType = EventType.fromName(userEvent.getEventName());
            switch (eventType) {
                case CREATE -> handleCreate(userEvent);
                case UPDATE -> handleUpdate(userEvent);
                case DELETE -> handleDelete(userEvent);
                default -> throw new IllegalArgumentException("Unsupported event type: " + userEvent.getEventName());
            }

        } catch (Exception e) {
            LOG.errorf(e, "Failed to process user event JSON: %s", eventJson);
            throw new RuntimeException("User event processing failed", e);
        }
    }

    private void handleCreate(UserEvent userEvent) {
        String name = (String) userEvent.getUserData().get("name");
        String email = (String) userEvent.getUserData().get("email");
        userEventOutputPort.createUser(name, email, userEvent.getCreatedBy());
        LOG.infof("Created user with email: %s", email);
    }

    private void handleUpdate(UserEvent userEvent) {
        Long userId = Long.valueOf(userEvent.getUserId());
        String name = (String) userEvent.getUserData().get("name");
        String email = (String) userEvent.getUserData().get("email");
        userEventOutputPort.updateUser(userId, name, email, userEvent.getUpdatedBy());
        LOG.infof("Updated user ID: %d", userId);
    }

    private void handleDelete(UserEvent userEvent) {
        Long userId = Long.valueOf(userEvent.getUserId());
        userEventOutputPort.deleteUser(userId, userEvent.getUpdatedBy());
        LOG.infof("Deleted user ID: %d", userId);
    }
}
