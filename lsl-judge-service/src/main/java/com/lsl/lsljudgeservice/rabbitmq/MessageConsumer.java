package com.lsl.lsljudgeservice.rabbitmq;

import cn.hutool.json.JSONUtil;
import com.lsl.lslcommon.rabbitmq.model.MQMessage;
import com.lsl.lsljudgeservice.judge.JudgeService;
import com.lsl.lslserviceclient.api.QuestionDubboService;
import com.lsl.model.codesandbox.JudgeInfo;
import com.lsl.model.entity.QuestionSubmit;
import com.lsl.model.enums.QuestionSubmitStatusEnum;
import com.rabbitmq.client.Channel;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

import static com.lsl.lslcommon.rabbitmq.constant.MQConstant.*;

@Component
@Slf4j
public class MessageConsumer {
    @Resource
    private JudgeService judgeService;

    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private MeterRegistry meterRegistry;

    @DubboReference(
            version = "1.0.0",
            protocol = "tri",
            providedBy = "lsl-question-service-dubbo"
    )
    private QuestionDubboService questionDubboService;

    // Redis key 前缀（用于消息去重和重试计数）
    private static final String MSG_PROCESSED_PREFIX = "mq:processed:";
    private static final String MSG_RETRY_PREFIX = "mq:retry:";


    // 指定程序监听的消息队列和确认机制
    @SneakyThrows
    @RabbitListener(queues = JUDGE_QUEUE, ackMode = "MANUAL")
    public void processMessage(MQMessage<Long> message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {

        String messageId = message.getMessageId();
        Long questionSubmitId = message.getPayload();

        try {
            // 消息去重 幂等
            String processedKey = MSG_PROCESSED_PREFIX + messageId;
            Boolean isProcessed = stringRedisTemplate.hasKey(processedKey);
            if (Boolean.TRUE.equals(isProcessed)) {
                log.warn("消息已处理，跳过: {}", message.getMessageId());
                channel.basicAck(deliveryTag, false);  //  去重消息直接 ACK
                return;
            }

            judgeService.doJudge(questionSubmitId);
            stringRedisTemplate.opsForValue().set(processedKey, "1", 24, TimeUnit.HOURS);
            channel.basicAck(deliveryTag, false);
            log.info("判题成功: submitId={}", questionSubmitId);

        } catch (Exception e) {
            log.error("判题失败: submitId={}, error={}", questionSubmitId, e.getMessage());
            String retryKey = MSG_RETRY_PREFIX + messageId;
            Long retryCount = stringRedisTemplate.opsForValue().increment(retryKey);
            stringRedisTemplate.expire(retryKey, 1, TimeUnit.HOURS);
            // 检查重试次数
            if (retryCount != null && retryCount > MAX_RETRY_COUNT) {
                log.error("消息超过最大重试次数({}次)，进入死信队列: messageId={}", MAX_RETRY_COUNT, messageId);
                channel.basicNack(deliveryTag, false, false);
            } else {
                //  未超过重试次数 → NACK + requeue=true → 重回队列重试
                log.warn("消息将重试(第{}次): messageId={}", retryCount, messageId);
                channel.basicNack(deliveryTag, false, true);
            }
        }
    }

    @RabbitListener(queues = JUDGE_DLQ_QUEUE, ackMode = "MANUAL")
    public void processDlq(MQMessage<Long> message, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        String messageId = message.getMessageId();
        Long submitId = message.getPayload();

        try {
            // 监控计数
            meterRegistry.counter("oj_judge_dlq_total").increment();
            log.error("死信告警---判题失败: messageId={}, submitId={}", messageId, submitId);

            // 查询提交记录
            QuestionSubmit submit = questionDubboService.getQuestionSubmitById(submitId);
            if (submit == null) {
                log.error("死信对应的提交不存在: submitId={}", submitId);
                channel.basicAck(deliveryTag, false);
                return;
            }

            Integer status = submit.getStatus();
            // 已经是终态（成功/失败），不再修改，只记日志
            if (QuestionSubmitStatusEnum.SUCCEED.getValue().equals(status) || QuestionSubmitStatusEnum.FAILED.getValue().equals(status)) {
                log.warn("死信对应的提交已经是终态, status={}, submitId={}", status, submitId);
                channel.basicAck(deliveryTag, false);
                return;
            }

            // 把状态更新为 FAILED，并写系统异常原因
            QuestionSubmit update = new QuestionSubmit();
            update.setId(submitId);
            update.setStatus(QuestionSubmitStatusEnum.FAILED.getValue());

            // 给用户显示异常
            JudgeInfo judgeInfo = new JudgeInfo();
            judgeInfo.setMessage("SYSTEM_ERROR");

            update.setJudgeInfo(JSONUtil.toJsonStr(judgeInfo));

            boolean ok = questionDubboService.getQuestionSubmitupdateById(update);
            if (!ok) {
                log.error("更新提交状态为 FAILED 失败, submitId={}", submitId);
            }

            // ACK 确认（防止死信队列堆积）
            channel.basicAck(deliveryTag, false);
        } catch (Exception e) {
            log.error("死信处理失败", e);
            // ACK丢弃
            try {
                channel.basicAck(deliveryTag, false);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    @Deprecated
    //@RabbitListener(queues = JUDGE_QUEUE, containerFactory = "batchContainerFactory", ackMode = "MANUAL")
    public void processBatch(List<MQMessage<Long>> messages, Channel channel, @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        log.info("批量接收到 {} 条判题消息", messages.size());

        List<MQMessage<Long>> failedMessages = new ArrayList<>();

        for (MQMessage<Long> message : messages) {
            String messageId = message.getMessageId();
            Long questionSubmitId = message.getPayload();

            try {
                // 去重检查
                String processedKey = MSG_PROCESSED_PREFIX + messageId;
                if (Boolean.TRUE.equals(stringRedisTemplate.hasKey(processedKey))) {
                    continue;
                }

                judgeService.doJudge(questionSubmitId);
                stringRedisTemplate.opsForValue().set(processedKey, "1", 24, TimeUnit.HOURS);

            } catch (Exception e) {
                log.error("判题失败: submitId={}", questionSubmitId);
                failedMessages.add(message);  // 收集失败的消息
            }
        }

        try {
            //  统一 ACK（因为失败的消息会被重发）
            channel.basicAck(deliveryTag, true);

            //  手动重发失败的消息到队列
            for (MQMessage<Long> failedMsg : failedMessages) {
                String retryKey = MSG_RETRY_PREFIX + failedMsg.getMessageId();
                Long retryCount = stringRedisTemplate.opsForValue().increment(retryKey);
                stringRedisTemplate.expire(retryKey, 1, TimeUnit.HOURS);

                if (retryCount != null && retryCount >= MAX_RETRY_COUNT) {
                    // 超过重试次数 → 发到死信队列
                    rabbitTemplate.convertAndSend(JUDGE_DLX_EXCHANGE, JUDGE_DLX_ROUTING_KEY, failedMsg);
                    log.error("消息进入死信队列: {}", failedMsg.getMessageId());
                } else {
                    // 未超过 → 重发到原队列（队尾）
                    rabbitTemplate.convertAndSend(JUDGE_EXCHANGE, JUDGE_ROUTING_KEY, failedMsg);
                    log.warn("消息重试(第{}次): {}", retryCount, failedMsg.getMessageId());
                }
            }
        } catch (Exception e) {
            log.error("消息处理失败", e);
        }
    }


}