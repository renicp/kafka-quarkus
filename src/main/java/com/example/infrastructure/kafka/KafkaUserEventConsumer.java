package com.example.infrastructure.kafka;

import com.example.domain.port.UserEventInputPort;
import io.smallrye.reactive.messaging.annotations.Blocking;
import io.smallrye.reactive.messaging.kafka.IncomingKafkaRecord;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.jboss.logging.Logger;
import java.util.concurrent.CompletionStage;

@ApplicationScoped
public class KafkaUserEventConsumer {

    private static final Logger LOG = Logger.getLogger(KafkaUserEventConsumer.class);

    @Inject
    UserEventInputPort userEventInputPort;

    @Incoming("users")
    @Blocking
    public CompletionStage<Void> consume(IncomingKafkaRecord<String, String> record) {
        String eventJson = record.getPayload();
        LOG.infof("Received user event: %s", eventJson);
        
        try {
            userEventInputPort.processUserEvent(eventJson);
            LOG.infof("Successfully processed user event, sending ACK");
            return record.ack();
        } catch (Exception e) {
            LOG.errorf("Consumer failed to process user event: %s", e.getMessage());
            return record.nack(e);
        }
    }
}