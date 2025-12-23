package com.lsl.lslquestionservice.rabbitmq.producer;


import com.lsl.lslcommon.rabbitmq.model.MQMessage;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Slf4j
@Component
@RequiredArgsConstructor
public class MQProducer {

    private final RabbitTemplate rabbitTemplate;


    /**
     * 发送消息（带包装）
     */
    public <T> void send(String exchange, String routingKey, T payload) {
        MQMessage<T> message = MQMessage.of(payload);
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
        log.info("发送消息: exchange={}, routingKey={}, messageId={}",
                exchange, routingKey, message.getMessageId());
    }

    /**
     * 发送延迟消息（用于重试） 需安装延迟插件
     */
    public <T> void sendDelay(String exchange, String routingKey, T payload, long delayMs) {
        MQMessage<T> message =MQMessage.of(payload);
        rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
            msg.getMessageProperties().setDelay((int) delayMs);
            return msg;
        });
        log.info("发送延迟消息: delay={}ms, messageId={}", delayMs, message.getMessageId());
    }


    /**
     * 发送消息
     * @param exchange
     * @param routingKey
     * @param message
     */
    public void sendMessage(String exchange, String routingKey, String message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }
}
