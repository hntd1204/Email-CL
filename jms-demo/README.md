# JMS Async Processing Demo (Spring Boot + ActiveMQ Artemis)

Đây là một ứng dụng Spring Boot mẫu về hệ thống xử lý bất đồng bộ kết hợp giao diện Web (Sử dụng Java Message Service - JMS).

## Các công nghệ được sử dụng:
- **Spring Boot 3.2.4**
- **Apache ActiveMQ Artemis** (Embedded broker)
- **Spring Web** (Xây dựng REST API & SSE)
- **Giao diện**: HTML/CSS/JavaScript thuần không cần thư viện bên thứ 3.

## Tính năng
- **Queue (Point-to-Point)**: Người dùng gửi thông tin từ giao diện Web (Giả lập gửi email/thông báo).
- Controller (`JmsWebController`) nhận request, đẩy thông điệp vào hàng đợi JMS (Queue) thông qua `JmsSender` rồi trả về phản hồi lập tức cho người dùng, giải phóng kết nối nhanh (Non-blocking HTTP request).
- `JmsReceiver` lắng nghe Queue ở background, lấy thông điệp ra để xử lý (giả lập delay 3 giây). Sau khi xử lý cập nhật trạng thái **PENDING → SUCCESS / FAILED** vào MySQL.
- **Topic (Publish/Subscribe)**: Người dùng broadcast thông báo → **TẤT CẢ** Subscriber (Phòng Marketing & Phòng IT) đồng thời nhận được.
- Khi xử lý xong, thông báo (Notification) được đẩy trực tiếp ngược về Front-end qua **Server-Sent Events (SSE)** thông qua `SseNotificationService`. Giao diện cập nhật tức thời luồng sự kiện mà không cần Refresh/F5.

## Cấu trúc thư mục ứng dụng
- `config/JmsConfig`: Cấu hình JMS, bộ chuyển đổi Jackson, factory cho cả Queue và Topic.
- `model/EmailMessage`: Đối tượng truyền tải trong Queue.
- `model/MessageLog`: Entity JPA lưu trạng thái message (PENDING → SUCCESS / FAILED).
- `service/JmsSender`: Producer cho Queue – dùng `JmsTemplate.convertAndSend()`.
- `service/JmsReceiver`: Consumer cho Queue – dùng `@JmsListener`, xử lý và cập nhật trạng thái.
- `service/TopicPublisher`: Producer cho Topic – broadcast đến toàn bộ Subscriber.
- `service/TopicSubscriberA`: Subscriber A (Phòng Marketing) lắng nghe Topic.
- `service/TopicSubscriberB`: Subscriber B (Phòng IT) lắng nghe Topic.
- `service/SseNotificationService`: Quản lý các kết nối SSE và gửi bản tin real-time.
- `controller/JmsWebController`: API Endpoint cho Queue, Topic và SSE.
- `src/main/resources/static/index.html`: Giao diện người dùng web.

## Cách chạy
1. Sử dụng IntelliJ IDEA / Eclipse hoặc VSCode mở thư mục `jms-demo`.
2. Khởi động **MySQL/XAMPP** và đảm bảo database `jms_demo_db` đã tồn tại.
3. Reload/Sync lại tệp `pom.xml` để tải thư viện Maven.
4. Chạy Class `JmsDemoApplication`.
5. Mở trình duyệt và truy cập: [http://localhost:8000](http://localhost:8000).

## Các API Endpoint
| Method | URL | Chức năng |
|--------|-----|----------|
| POST | `/api/messages/send` | Gửi message vào Queue |
| POST | `/api/messages/publish-topic` | Broadcast lên Topic |
| GET | `/api/messages/stream` | Kết nối SSE real-time |
| GET | `/api/messages/logs` | Xem DB logs |
| GET | `/api/messages/inbox?email=` | Xem hộp thư đến |
