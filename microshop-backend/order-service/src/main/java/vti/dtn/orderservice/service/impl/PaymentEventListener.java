package vti.dtn.orderservice.service.impl;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;
import vti.dtn.orderservice.event.PaymentEvent;
import vti.dtn.orderservice.service.OrderService;

@Component
@RequiredArgsConstructor
public class PaymentEventListener {

    private final OrderService orders;
    private final JsonMapper json;

    public void onPaymentEvent (String message) {
        PaymentEvent event = json.readValue(message, PaymentEvent.class);

        switch (event) {
            case PaymentEvent.PaymentSucceeded e -> orders.markPaid(e.orderId(), e.amount());
            case PaymentEvent.PaymentFailed e -> orders.markPaymentFailed(e.orderId(), e.reason());
        }
    }
}
