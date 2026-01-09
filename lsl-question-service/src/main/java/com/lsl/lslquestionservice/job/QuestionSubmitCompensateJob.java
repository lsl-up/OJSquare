package com.lsl.lslquestionservice.job;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lsl.lslquestionservice.rabbitmq.producer.MQProducer;
import com.lsl.lslquestionservice.service.QuestionSubmitService;
import com.lsl.model.entity.QuestionSubmit;
import com.lsl.model.enums.QuestionSubmitStatusEnum;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

import static com.lsl.lslcommon.rabbitmq.constant.MQConstant.JUDGE_EXCHANGE;
import static com.lsl.lslcommon.rabbitmq.constant.MQConstant.JUDGE_ROUTING_KEY;

@Component
@Slf4j
public class QuestionSubmitCompensateJob {

    @Resource
    private QuestionSubmitService questionSubmitService;

    @Resource
    private MQProducer mqProducer;

    @Resource
    private MeterRegistry meterRegistry;

    @Scheduled(cron = "0 */10 * * * ?") // 每10分钟（原为每分钟）
    public void compensate() {
        Date waitingThreshold = new Date(System.currentTimeMillis() - 30_000L);
        Date runningThreshold = new Date(System.currentTimeMillis() - 5 * 60_000L);
        // 1. 查出超时 WAITING 的
        List<QuestionSubmit> waitingList = questionSubmitService.list(
            new QueryWrapper<QuestionSubmit>()
                .eq("status", QuestionSubmitStatusEnum.WAITING.getValue())
                .lt("createTime", waitingThreshold)
        );

        // 2. 查出超时 RUNNING 的
        List<QuestionSubmit> runningList = questionSubmitService.list(
            new QueryWrapper<QuestionSubmit>()
                .eq("status", QuestionSubmitStatusEnum.RUNNING.getValue())
                .lt("updateTime", runningThreshold)
        );

        List<QuestionSubmit> mergedList = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        for (QuestionSubmit submit : waitingList) {
            if (submit.getId() != null && seen.add(submit.getId())) {
                mergedList.add(submit);
            }
        }
        for (QuestionSubmit submit : runningList) {
            if (submit.getId() != null && seen.add(submit.getId())) {
                mergedList.add(submit);
            }
        }

        // 合并去重后，对每个 submit 进行补偿
        for (QuestionSubmit submit : mergedList) {
            Long submitId = submit.getId();
            try {
                // 重置状态为 WAITING
                QuestionSubmit update = new QuestionSubmit();
                update.setId(submitId);
                update.setStatus(QuestionSubmitStatusEnum.WAITING.getValue());
                questionSubmitService.updateById(update);

                // 再次发送 MQ 消息
                mqProducer.send(JUDGE_EXCHANGE, JUDGE_ROUTING_KEY, submitId);

                meterRegistry.counter("oj_judge_compensate_total").increment();
                log.warn("补偿重判提交: submitId={}", submitId);
            } catch (Exception e) {
                log.error("补偿重判失败: submitId={}", submitId, e);
                meterRegistry.counter("oj_judge_compensate_error_total").increment();
            }
        }
    }
}