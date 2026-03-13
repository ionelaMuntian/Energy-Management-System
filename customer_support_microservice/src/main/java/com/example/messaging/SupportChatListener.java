package com.example.customer_support_microservice.messaging;

import com.example.customer_support_microservice.config.RabbitConfig;
import com.example.customer_support_microservice.dto.ChatMessage;
import com.example.customer_support_microservice.rules.RuleEngine;
import com.example.customer_support_microservice.ai.AiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class SupportChatListener {

    private static final Logger log = LoggerFactory.getLogger(SupportChatListener.class);

    private final RuleEngine rules;
    private final RabbitTemplate rabbit;
    private final AiClient ai;

    public SupportChatListener(RuleEngine rules, RabbitTemplate rabbit, AiClient ai) {
        this.rules = rules;
        this.rabbit = rabbit;
        this.ai = ai;
    }

    @RabbitListener(queues = RabbitConfig.Q_SUPPORT_IN)
    public void onIncoming(ChatMessage msg) {

        log.info("[Support] Message from user {} → {}", msg.userId(), msg.text());

        String reply = rules.answer(msg.text())
                .orElse(ai.generate(msg.text()));

        ChatMessage response = new ChatMessage(
                msg.sessionId(),
                "support",
                "support-bot",
                "support",
                reply,
                System.currentTimeMillis()
        );

        rabbit.convertAndSend(
                RabbitConfig.EXCHANGE_CHAT,
                RabbitConfig.RK_CHAT_OUT,
                response
        );

        log.info("[Support] Reply sent → {}", reply);
    }
}
