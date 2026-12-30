# Bài 02 · Dự án Spring Boot đầu tiên

Maven reactor quản lý ba ứng dụng Java 21. Mỗi ứng dụng có điểm khởi động và file JAR riêng. `frontend/` dùng React và build độc lập, với lockfile npm.

| Ứng dụng | Cổng local | Lệnh chạy tại thư mục gốc |
|---|---:|---|
| Identity Service | 9000 | `java -jar identity-service/target/identity-service-0.1.0-SNAPSHOT.jar` |
| Web BFF | 8080 | `java -jar web-bff/target/web-bff-0.1.0-SNAPSHOT.jar` |
| Sample Service | 8081 | `java -jar sample-service/target/sample-service-0.1.0-SNAPSHOT.jar` |
| Frontend | 5173 | `npm --prefix frontend run dev` |

Spring Boot 4.2.1 được pin ở parent POM và quản lý phiên bản Spring theo BOM. Maven Wrapper pin Maven 3.9.16. [Spring Boot 4.2.1](https://spring.io/blog/2026/12/17/spring-boot-4-2-1-available-now/) · [Apache Maven](https://maven.apache.org/download.cgi)

Chạy `.\mvnw.cmd verify` tại thư mục gốc. Mỗi module có smoke test khởi động máy chủ HTTP trên cổng ngẫu nhiên. Chạy `npm --prefix frontend ci` và `npm --prefix frontend run build` để kiểm tra kiểu TypeScript và build frontend từ lockfile. Bài 02 thuộc PB-12 và NFR-06.
