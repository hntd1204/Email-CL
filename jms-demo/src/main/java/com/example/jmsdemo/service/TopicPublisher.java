package com.example.jmsdemo.service;

import com.example.jmsdemo.config.JmsConfig;
import jakarta.jms.ConnectionFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.support.converter.MessageConverter;
import org.springframework.stereotype.Service;

/**
 * JMS Producer gửi message theo mô hình TOPIC (Publish/Subscribe).
 * Một message được broadcast đến TẤT CẢ các Subscriber đang lắng nghe.
 *
 * NOTE: JmsTemplate được tạo thủ công (không dùng @Bean) để tránh ghi đè
 * auto-configured JmsTemplate của Spring Boot (vốn dùng cho Queue).
 */
@Slf4j
@Service
public class TopicPublisher {

    private final JmsTemplate topicJmsTemplate;

    // Tạo JmsTemplate riêng với pubSubDomain=true cho Topic
    public TopicPublisher(ConnectionFactory connectionFactory,
                          MessageConverter messageConverter) {
        JmsTemplate template = new JmsTemplate(connectionFactory);
        template.setPubSubDomain(true); // BẬT Pub/Sub mode
        template.setMessageConverter(messageConverter);
        this.topicJmsTemplate = template;
    }

    public void publish(String announcement) {
        log.info("Broadcasting to Topic [{}]: {}", JmsConfig.TOPIC_NAME, announcement);
        topicJmsTemplate.convertAndSend(JmsConfig.TOPIC_NAME, announcement);
        log.info("Broadcast sent successfully.");
    }
}
