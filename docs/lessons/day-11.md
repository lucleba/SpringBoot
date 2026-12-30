# Bài 11 · REST Controller đầu tiên

`GET /livez` trả HTTP 200 với trạng thái tiến trình BFF. Health check upstream được quản lý riêng để việc Identity tạm lỗi vẫn cho tiến trình BFF phản hồi.

Chạy `.\mvnw.cmd -pl web-bff verify`. Test dùng cổng ngẫu nhiên để kiểm tra HTTP status, content type và nội dung JSON. [Nguồn Bài 11](https://notebook.google.com/notebook/ae661a5d-4cb2-410c-af34-7f4951a6fd5c)
