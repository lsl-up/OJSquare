package com.lsl.lslcommon.rabbitmq.constant;

public class MQConstant {

    // 正常业务：Direct 模式（直连）
    public static final String JUDGE_EXCHANGE = "judge.exchange";
    public static final String JUDGE_QUEUE = "judge.queue";
    public static final String JUDGE_ROUTING_KEY = "judge.routing";

    // 这里的“DLQ”就是 Dead Letter Queue（死信队列）的缩写
    // 当消息处理失败且重试耗尽，或者消息过期了，就会被扔到这里
    public static final String JUDGE_DLX_EXCHANGE = "judge.dlx.exchange"; // 死信交换机
    public static final String JUDGE_DLQ_QUEUE = "judge.dlq.queue";       // 死信队列
    public static final String JUDGE_DLX_ROUTING_KEY = "judge.dlx.routing";


    public static final Long MAX_RETRY_COUNT = 3L;
}
