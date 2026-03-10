package com.example.jmsdemo.service;

import com.example.jmsdemo.config.JmsConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Service;

/**
 * JMS Consumer lắng nghe TOPIC (Pub/Sub) - Subscriber A (Phòng Marketing).
 * Cùng với TopicSubscriberB, cả 2 đều nhận CÙNG MỘT message được broadcast.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicSubscriberA {

    private final SseNotificationService notificationService;

    @JmsListener(destination = JmsConfig.TOPIC_NAME, containerFactory = "myTopicFactory")
    public void receiveAnnouncement(String announcement) {
        log.info("[Subscriber A - Phòng Marketing] Nhận broadcast từ Topic: {}", announcement);
        notificationService.notifyFrontend(
                "📣 [Subscriber A - Phòng Marketing] Đã nhận broadcast: \"" + announcement + "\"");
    }
}
