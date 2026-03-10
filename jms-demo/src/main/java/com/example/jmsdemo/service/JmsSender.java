package com.example.jmsdemo.service;

import com.example.jmsdemo.config.JmsConfig;
import com.example.jmsdemo.model.EmailMessage;
import com.example.jmsdemo.model.MessageLog;
import com.example.jmsdemo.repository.MessageLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class JmsSender {

    private final JmsTemplate jmsTemplate;
    private final MessageLogRepository messageLogRepository;

    public void sendMessage(EmailMessage message) {
        log.info("Saving message to database before queuing...");

        // 1. Lưu bản ghi vào Database với trạng thái PENDING
        MessageLog messageLog = new MessageLog();
        messageLog.setRecipient(message.getTo());
        messageLog.setSubject(message.getSubject());
        messageLog.setBody(message.getBody());   // Lưu nội dung thư
        messageLog.setStatus("PENDING");
        messageLog.setRequestTimestamp(message.getTimestamp());
        messageLogRepository.save(messageLog);

        // 2. Gắn ID của CSDL vào món hàng đem đi giao (để người nhận biết mã đơn hàng)
        message.setLogId(messageLog.getId());

        // 3. Đánh rơi kiện hàng vào Queue
        log.info("Sending message asynchronously to queue: {}", JmsConfig.QUEUE_NAME);
        jmsTemplate.convertAndSend(JmsConfig.QUEUE_NAME, message);
        log.info("Message sent: {}", message);
    }
}
