# Bài 07 · Bean Scope và Lifecycle

Lab kiểm tra singleton dùng chung, prototype tạo mới và callback đóng tài nguyên khi context kết thúc.

Chạy `.\mvnw.cmd -f labs/day-07/pom.xml verify` ở thư mục gốc. Lab dùng context riêng và đứng ngoài Maven reactor của các dịch vụ. [NotebookLM Bài 07](https://notebook.google.com/notebook/4443102d-cd7d-46f6-ba8b-e5029e26ddd9)

Test kiểm tra trạng thái kết nối trước và sau khi đóng context.
