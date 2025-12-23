package com.lsl.lslcommon.rabbitmq.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.lsl.lslcommon.rabbitmq.constant.MQConstant.*;


@Configuration
public class RabbitMQConfig {
    /**
     * 1. 消息序列化配置
     * 将默认的 Java 序列化（二进制）改为 JSON 序列化
     * 好处：管理后台能看懂消息，且跨语言兼容性好
     */
    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    /**
     * 2. 生产者模板配置
     * 主要是为了把上面的 JSON 转换器塞进去
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }


    /**
     * 3. 消费者工厂配置（开启批量消费的核心！）
     * 以后在 @RabbitListener 注解里指定 containerFactory = "batchContainerFactory"
     */
    @Bean("batchContainerFactory")
    public SimpleRabbitListenerContainerFactory batchContainerFactory(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);

        //  开启批量监听
        factory.setBatchListener(true);
        factory.setConsumerBatchEnabled(true);
        //  每次最大拉取 100 条
        factory.setBatchSize(100);

        //  设置为手动确认 (Manual ACK)
        // 这样我们才能在代码里精细控制：处理成功了才 ACK，处理失败了可以 NACK
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);

        return factory;
    }

    // 声明队列和交换机
    // 这里声明是为了保证即使判题服务没启动，消息发出去也有地方存

    //  死信交换机和队列
    @Bean
    public DirectExchange judgeDlxExchange() {
        return new DirectExchange(JUDGE_DLX_EXCHANGE, true, false);
    }

    @Bean
    public Queue judgeDlq() {
        return QueueBuilder.durable(JUDGE_DLQ_QUEUE).build(); // 持久化
    }

    @Bean
    public Binding judgeDlxBinding() {
        return BindingBuilder.bind(judgeDlq()).to(judgeDlxExchange()).with(JUDGE_DLX_ROUTING_KEY);
    }

    // 主交换机和队列（带死信配置）
    @Bean
    public DirectExchange judgeExchange() {
        return new DirectExchange(JUDGE_EXCHANGE, true, false);
    }

    //“消息死亡”那一刻（例如你在消费者里 basicNack(requeue=false) 或 TTL 过期），
    // Broker 会读取主队列参数中的这两项，将该消息“重新发布（re-publish）”到 judge.dlx.exchange，并使用 judge.dlx.routing 路由到绑定的 judge.dlq.queue。
    @Bean
    public Queue judgeQueue() {
        return QueueBuilder.durable(JUDGE_QUEUE)
                // 绑定死信交换机
                .withArgument("x-dead-letter-exchange", JUDGE_DLX_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", JUDGE_DLX_ROUTING_KEY)
                // 消息TTL
                .withArgument("x-message-ttl", 60000)
                .build();
    }

    @Bean
    public Binding judgeBinding() {
        return BindingBuilder.bind(judgeQueue()).to(judgeExchange()).with(JUDGE_ROUTING_KEY);
    }


}
