package vti.dtn.orderservice.service.impl;

import tools.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import vti.dtn.orderservice.event.OrderEvent;
import vti.dtn.orderservice.event.Topics;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventPublisher {
    private final ApplicationEventPublisher springEvents;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public void publish(OrderEvent event) {
        springEvents.publishEvent(event);
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    void sendAfterCommit(OrderEvent event) {
        // Key = orderId: moi event cua cung 1 order vao cung partition -> giu dung thu tu
        kafka.send(Topics.ORDER_EVENTS, event.orderId().toString(), json.writeValueAsString(event))
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish {} for order {}", event.getClass().getSimpleName(), event.orderId(), ex);
                    } else {
                        log.info("Published {} for order {} -> {}-{}@{}", event.getClass().getSimpleName(), event.orderId(),
                                result.getRecordMetadata().topic(), result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
