# Bài 13 · RequestBody và DTO

DTO đăng ký ở biên Identity nhận email, tên người dùng và mật khẩu. Email và tên được bỏ khoảng trắng ngoài cùng và chuẩn hóa chữ thường theo cùng locale. Mật khẩu giữ nguyên dữ liệu nhập. `toString()` không chứa dữ liệu đăng ký.

Chạy `.\mvnw.cmd -pl identity-service verify` để xác minh mapping JSON và chuẩn hóa. Bài này phục vụ PB-01 và FR-01. [Nguồn Bài 13](https://notebook.google.com/notebook/32e36527-02a9-4fa4-ba82-59a9a79802aa)
