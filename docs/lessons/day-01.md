# Bài 01 · Spring ra đời để làm gì?

Một chương trình Java có thể tự tạo và nối các đối tượng qua constructor. Khi chương trình cần nhiều adapter và môi trường chạy, việc nối thủ công khiến nơi khởi tạo phụ thuộc vào từng triển khai cụ thể. Spring Framework gom việc tạo và quản lý vòng đời đối tượng vào IoC container. Lớp nghiệp vụ khai báo đối tượng nó cần qua constructor, và container chọn bean theo cấu hình. Nhờ vậy, cùng một lớp có thể nhận adapter thật khi chạy hoặc fixture khi kiểm thử. [Why Spring](https://spring.io/why-spring/)

Spring Boot dùng container đó và bổ sung starters, auto-configuration, cấu hình ngoài và máy chủ nhúng. Mỗi dịch vụ có thể quản lý context và vòng đời riêng, dựa trên cùng một bộ phiên bản phụ thuộc. [Spring Boot](https://spring.io/projects/spring-boot)

| Thành phần | Trách nhiệm trong dự án |
|---|---|
| Frontend | Thu thập dữ liệu biểu mẫu, gọi BFF và khởi tạo chuyển hướng đăng nhập |
| Web BFF | Quản lý phiên trình duyệt và token phía server, bảo vệ CSRF |
| Identity Service | Quản lý tài khoản, xác thực, challenge email, vai trò và phát hành token |
| Microservice mẫu | Kiểm tra access token và quyền của người gọi trên tài nguyên mẫu |

Ví dụ cho các bài sau là tác vụ gửi email nhận `EmailSender` qua constructor. Test có thể cấp adapter giữ thư trong bộ nhớ để kiểm tra việc gửi và retry. Adapter SMTP được cấu hình ở môi trường triển khai tương ứng. [Thiết kế kiến trúc](../03-architecture.md)

Nguồn của bài là [NotebookLM Ngày 01](https://notebook.google.com/notebook/49fdbcc7-2f89-4368-8c35-8d34697b32da) và video cùng chủ đề trong thư mục gốc `D:/SpringBoot`. Tên và thời lượng 8 phút 43 giây được đối chiếu từ file địa phương.

Đầu ra phục vụ PB-12 và NFR-07. Kiểm tra bằng bảng đủ ngày 01–99, có 99 tên nhánh riêng, giữ liên kết đúng theo danh sách nguồn và có đồ thị phụ thuộc không chu trình. Bài 02 hiện thực các điểm khởi động Java.
