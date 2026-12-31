# Day 21: JPA và Hibernate ORM

Identity Service có Spring Data JPA và driver PostgreSQL, với datasource lấy từ biến môi trường ở profile `prod`. Hibernate chỉ `validate` schema ở production; migration và entity thuộc các bài sau. `open-in-view` tắt để tránh truy vấn ngầm ở tầng web.

Local: đặt `JAVA_HOME` về JDK 21 rồi chạy `./mvnw.cmd -pl identity-service -am verify`. Test local dùng H2 tạm thời. PR chạy thêm test khởi động JPA trên PostgreSQL 16 thật qua GitHub Actions. Không dùng profile `postgres-test` như cấu hình production.
