package com.example.jmsdemo.service;

import com.example.jmsdemo.config.JmsConfig;
import com.example.jmsdemo.model.EmailMessage;
import com.example.jmsdemo.model.MessageLog;
import com.example.jmsdemo.repository.MessageLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Service;


@Slf4j
@Service
@RequiredArgsConstructor
public class JmsReceiver {

    // We will use this service to keep track of processed messages
    private final SseNotificationService notificationService;
    private final MessageLogRepository messageLogRepository;

    @JmsListener(destination = JmsConfig.QUEUE_NAME, containerFactory = "myFactory")
    public void receiveMessage(EmailMessage message) {
        log.info("Received JMS message: {}", message);

        // Lấy bản ghi log từ DB ngay từ đầu để cập nhật trạng thái sau
        MessageLog messageLog = null;
        if (message.getLogId() != null) {
            messageLog = messageLogRepository.findById(message.getLogId()).orElse(null);
        }

        try {
            // Giả lập xử lý nặng (gửi email thật, tính toán, v.v.)
            log.info("Processing message... (simulating 3 seconds work)");
            Thread.sleep(3000);

            // Cập nhật trạng thái SUCCESS vào DB
            if (messageLog != null) {
                messageLog.setStatus("SUCCESS");
                messageLog.setCompleteTimestamp(System.currentTimeMillis());
                messageLogRepository.save(messageLog);
            }

            log.info("Finished processing message for: {}", message.getTo());

            // Thông báo thành công về Frontend qua SSE
            notificationService.notifyFrontend(
                    "✅ Consumer xử lý THÀNH CÔNG: Email [" + message.getSubject()
                            + "] đã gửi đến [" + message.getTo() + "]");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            // Cập nhật trạng thái FAILED khi bị ngắt
            if (messageLog != null) {
                messageLog.setStatus("FAILED");
                messageLog.setCompleteTimestamp(System.currentTimeMillis());
                messageLogRepository.save(messageLog);
            }
            log.error("Message processing was interrupted for: {}", message.getTo());
            notificationService.notifyFrontend(
                    "❌ Consumer xử lý THẤT BẠI: Email gửi đến [" + message.getTo() + "] bị ngắt!");

        } catch (Exception e) {
            // Cập nhật trạng thái FAILED khi có lỗi bất kỳ
            if (messageLog != null) {
                messageLog.setStatus("FAILED");
                messageLog.setCompleteTimestamp(System.currentTimeMillis());
                messageLogRepository.save(messageLog);
            }
            log.error("Error processing message for {}: {}", message.getTo(), e.getMessage());
            notificationService.notifyFrontend(
                    "❌ Consumer xử lý THẤT BẠI: Email gửi đến [" + message.getTo()
                            + "] - Lỗi: " + e.getMessage());
        }
    }
}
