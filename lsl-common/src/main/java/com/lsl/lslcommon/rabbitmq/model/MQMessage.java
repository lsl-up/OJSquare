package com.lsl.lslcommon.rabbitmq.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * 通用消息体（快递盒）
 * @param <T> 消息内容的类型（比如 Long, String, User 等）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MQMessage<T> implements Serializable {
    /**
     * 消息唯一ID（防伪标识）
     * 消费者用它来做幂等性校验
     */
    private String messageId;

    /**
     * 实际的消息内容（干货）
     */
    private T payload;

    /**
     * 发送时间（用于排查延迟问题）
     */
    private LocalDateTime createTime;

    /**
     * 重试次数（初始为 0）
     * 消费者处理失败时，如果 retryCount < 3，就 +1 发回队列重试
     */
    private int retryCount;

    /**
     * 快速构建方法
     */
    public static <T> MQMessage<T> of(T payload) {
        return MQMessage.<T>builder()
                .messageId(UUID.randomUUID().toString()) // 自动生成唯一ID
                .payload(payload)
                .createTime(LocalDateTime.now())
                .retryCount(0)
                .build();
    }
}
