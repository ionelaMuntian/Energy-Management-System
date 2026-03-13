package com.example.monitoring_microservice.messaging;

import com.example.monitoring_microservice.dto.OverconsumptionNotification;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class NotificationPublisher {

    public static final String EXCHANGE_NOTIFY = "em.notify";
    public static final String RK_OVERCONSUMPTION = "overconsumption";

    private final RabbitTemplate rabbit;

    public NotificationPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public void publish(OverconsumptionNotification n) {
        rabbit.convertAndSend(EXCHANGE_NOTIFY, RK_OVERCONSUMPTION, n);
    }
}
