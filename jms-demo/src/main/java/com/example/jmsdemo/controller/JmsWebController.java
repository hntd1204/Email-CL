package com.example.jmsdemo.controller;

import com.example.jmsdemo.model.EmailMessage;
import com.example.jmsdemo.model.MessageLog;
import com.example.jmsdemo.repository.MessageLogRepository;
import com.example.jmsdemo.service.JmsSender;
import com.example.jmsdemo.service.SseNotificationService;
import com.example.jmsdemo.service.TopicPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class JmsWebController {

    private final JmsSender jmsSender;
    private final SseNotificationService sseService;
    private final MessageLogRepository messageLogRepository;
    private final TopicPublisher topicPublisher;

    @GetMapping("/logs")
    public List<MessageLog> getLogs() {
        return messageLogRepository.findAll();
    }

    // [API cho Hộp Thư Đến] - Trả về các món thư đã tới (SUCCESS) của một email cụ thể
    @GetMapping("/inbox")
    public List<MessageLog> getInbox(@RequestParam String email) {
        return messageLogRepository.findByRecipientAndStatusOrderByIdDesc(email, "SUCCESS");
    }

    // ===== QUEUE (Point-to-Point) =====
    @PostMapping("/send")
    public ResponseEntity<?> sendMessage(@RequestBody EmailMessage message) {
        log.info("Received web request to send message");
        message.setTimestamp(System.currentTimeMillis());
        jmsSender.sendMessage(message);
        return ResponseEntity.ok(Map.of("status", "Message accepted for asynchronous processing"));
    }

    @GetMapping("/stream")
    public SseEmitter streamUpdates() {
        SseEmitter emitter = new SseEmitter(0L); // 0L means no timeout
        sseService.addEmitter(emitter);
        return emitter;
    }

    // ===== TOPIC (Publish/Subscribe) =====
    @PostMapping("/publish-topic")
    public ResponseEntity<?> publishToTopic(@RequestBody Map<String, String> body) {
        String announcement = body.get("announcement");
        log.info("Broadcasting to Topic: {}", announcement);
        topicPublisher.publish(announcement);
        return ResponseEntity.ok(Map.of("status",
                "Broadcast da duoc gui den tat ca Subscriber cua Topic!"));
    }
}
