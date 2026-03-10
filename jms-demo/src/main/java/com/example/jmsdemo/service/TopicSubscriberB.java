package com.example.jmsdemo.service;

import com.example.jmsdemo.config.JmsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Service;

/**
 * JMS Consumer lắng nghe TOPIC (Pub/Sub) - Subscriber B (Phòng IT).
 * Cùng với TopicSubscriberA, cả 2 đều nhận CÙNG MỘT message được broadcast.
 * Đây là điểm khác biệt cốt lõi giữa Topic và Queue:
 * - QUEUE: chỉ 1 Consumer nhận message
 * - TOPIC: TẤT CẢ Subscriber đều nhận message
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicSubscriberB {

    private final SseNotificationService notificationService;

    @JmsListener(destination = JmsConfig.TOPIC_NAME, containerFactory = "myTopicFactory")
    public void receiveAnnouncement(String announcement) {
        log.info("[Subscriber B - Phòng IT] Nhận broadcast từ Topic: {}", announcement);
        notificationService.notifyFrontend(
                "📣 [Subscriber B - Phòng IT] Đã nhận broadcast: \"" + announcement + "\"");
    }
}
