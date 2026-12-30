# Bài 09 · Profiles

Profile `prod` kích hoạt cấu hình HTTPS cho các upstream của BFF và chính sách cookie cho BFF/Identity. Khi chạy profile này cần đặt `IDENTITY_ORIGIN` và `SAMPLE_SERVICE_ORIGIN` qua cấu hình môi trường.

Chạy `.\mvnw.cmd -pl web-bff,identity-service verify`. Test kiểm tra khởi động với cấu hình thiếu, origin HTTP và hai origin HTTPS. [Nguồn Bài 09](https://notebook.google.com/notebook/f37dbb26-a0eb-409f-8415-a0fdcd6b2707)
