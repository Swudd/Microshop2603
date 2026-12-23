package vti.dtn.paymentservice.service;


import vti.dtn.paymentservice.events.OrderEvent;
import vti.dtn.paymentservice.events.PaymentEvent;
import vti.dtn.paymentservice.events.Topics;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Lang nghe topic order-events. Chi quan tam PaymentRequested, bo qua cac event khac.
 * Xu ly xong (transaction DB da commit trong WalletService.pay) moi gui ket qua len payment-events.
 */
@Slf4j
@Component
public class OrderEventListener {

    private final WalletService wallet;
    private final KafkaTemplate<String, String> kafka;
    private final JsonMapper json;

    public OrderEventListener(WalletService wallet, KafkaTemplate<String, String> kafka, JsonMapper json) {
        this.wallet = wallet;
        this.kafka = kafka;
        this.json = json;
    }

    @KafkaListener(topics = Topics.ORDER_EVENTS)
    public void onOrderEvent(String message) {
        log.info("onOrderEvent|consume a event|message: {}", message);
        OrderEvent event = json.readValue(message, OrderEvent.class);
        switch (event) {
            case OrderEvent.PaymentRequested request -> wallet.pay(request).ifPresent(this::send);
            case OrderEvent.OrderPlaced _, OrderEvent.OrderPaid _, OrderEvent.OrderPaymentFailed _ -> {
                // khong lien quan toi payment
            }
        }
    }

    private void send(PaymentEvent result) {
        log.info("send|start|result: {}", result.orderId().toString());
        kafka.send(Topics.PAYMENT_EVENTS, result.orderId().toString(), json.writeValueAsString(result)).join();
    }
}
