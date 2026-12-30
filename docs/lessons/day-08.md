# Bài 08 · Properties và YAML

BFF bind origin của hai dịch vụ và hai timeout qua `login.upstream`. Các giá trị trong YAML phục vụ local. Spring chuẩn hóa thời lượng thành `Duration` và báo lỗi cấu hình trước khi phục vụ request.

Chạy `.\mvnw.cmd -pl web-bff verify` để kiểm tra binding hợp lệ và từ chối origin hoặc timeout sai. [Nguồn Bài 08](https://notebook.google.com/notebook/8afc5ffa-d056-4611-b942-4e220072a267)
