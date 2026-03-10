package com.example.jmsdemo.repository;

import com.example.jmsdemo.model.MessageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface MessageLogRepository extends JpaRepository<MessageLog, Long> {
    // Hàm này giúp lọc tìm tất cả các thư đã tới đích (SUCCESS) theo đúng địa chỉ
    // email, và lấy thư mới nhất đưa lên đầu
    List<MessageLog> findByRecipientAndStatusOrderByIdDesc(String recipient, String status);
}
