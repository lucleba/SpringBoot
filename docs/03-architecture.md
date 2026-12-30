# Kiến trúc giải pháp — Nền tảng đăng nhập

Dựa trên [đặc tả BA](02-requirements.md) và [Product Backlog](01-product-backlog.md). Đây là phương án đề xuất. Các mục chờ xác nhận trong BA vẫn giữ nguyên khi phân công triển khai.

## Thành phần và ranh giới

```mermaid
flowchart LR
    U["Trình duyệt"] --> E["HTTPS ingress"]
    E --> F["Frontend SPA"]
    E --> B["Web BFF · Spring Boot"]
    U --> I["Identity Service · Spring Boot"]
    B -->|"OIDC và đổi mã lấy token"| I
    I -->|"OAuth/OIDC theo nhà cung cấp"| P["Google / Facebook / SSO"]
    I --> D[("PostgreSQL · Identity")]
    I --> W["Worker gửi email"]
    W --> M["Nhà cung cấp email"]
    B --> R[("Redis · phiên web")]
    B -->|"Access token theo audience"| S["Microservice nghiệp vụ"]
    S -.->|"Metadata và JWKS"| I
```

- **Frontend và Web BFF triển khai riêng.** Đề xuất ingress phục vụ SPA và chuyển `/api` sang BFF dưới cùng một origin công khai. Trình duyệt giữ cookie phiên BFF. BFF quản lý token ở server, chống CSRF và gọi các API được phép. Identity Service cung cấp trang xác thực và các endpoint giao thức riêng. SPA khởi tạo luồng đăng nhập qua BFF.
- **Identity Service** là nguồn sự thật cho tài khoản, mật khẩu, xác minh email, liên kết danh tính, vai trò và phát hành token. Các chức năng này nằm trong một service để giữ nguyên tử dữ liệu xác thực. Email worker đọc outbox, có thể chạy cùng bản triển khai Identity ban đầu rồi tách tiến trình khi cần.
- **Microservice tiêu thụ** là OAuth2 Resource Server. Mỗi service kiểm tra token và quyền trên tài nguyên của mình, có phạm vi dữ liệu riêng. BFF chỉ chuyển tiếp token cho audience được cấp. Gọi service-to-service dùng danh tính ứng dụng riêng nếu có nhu cầu, giới hạn theo client và scope.

## Tech stack đề xuất

| Thành phần | Công nghệ | Phạm vi |
|---|---|---|
| Backend | Java 21 LTS, Maven Wrapper, Spring Boot, Spring MVC, Bean Validation | Identity, BFF, contracts và kiểm thử. Chốt phiên bản Spring Boot còn hỗ trợ khi khởi tạo và dùng BOM đi kèm. |
| Phát hành và liên kết danh tính | Spring Security Authorization Server, Spring Security OAuth2 Client, Spring Security OAuth2 Resource Server | Identity phát OIDC/OAuth tokens, làm client với Google/Facebook hoặc SSO đã duyệt. Dịch vụ tiêu thụ xác thực token. |
| Dữ liệu | PostgreSQL, Spring Data JPA, Flyway | Schema tài khoản và định danh ngoài, challenge, outbox và audit. Authorization Server dùng lưu trữ client/authorization bền vững. |
| Phiên và giới hạn tần suất | Spring Session Data Redis, Redis | Lưu phiên BFF và phiên Identity nếu chạy nhiều replica, dùng namespace riêng. Có thể dùng Redis cho giới hạn tần suất phân tán. PostgreSQL giữ trạng thái nghiệp vụ. |
| Email | Worker Spring Boot, giao diện `EmailSender`, adapter SMTP hoặc HTTP API | Chọn nhà cung cấp sau khi biết môi trường. Production có kiểm tra tên miền và theo dõi lỗi giao nhận. |
| Frontend | React + TypeScript + Vite, hoặc stack FE hiện hữu | Phương án đề xuất, tích hợp bằng HTTPS, OpenAPI và luồng chuyển hướng. |
| Kiểm thử và triển khai | JUnit, Spring Security Test, MockMvc, Testcontainers, Docker, OpenAPI | Test đơn vị, tích hợp PostgreSQL/Redis, kiểm thử giao thức và end-to-end. Dùng Docker Compose cho local. Pipeline CI/CD và nền tảng production chốt theo tổ chức. |
| Vận hành | Actuator, Micrometer, OpenTelemetry, log JSON | Đo độ trễ, lỗi theo điểm vào/provider, kết quả giao email và theo dõi bằng correlation ID. Bảo vệ các endpoint vận hành. |

Tham chiếu tích hợp Spring: [Authorization Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/authorization-server/index.html) · [OAuth2 Login](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/core.html) · [Resource Server JWT](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html).

## Điểm tích hợp SSO tổ chức (PB-05 / FR-05)

- Đề xuất adapter OIDC đầu tiên bằng Spring Security OAuth2 Client, nghiệm thu với IdP mô phỏng. Giao thức production sẽ được quyết định khi biết IdP thật.
- Cấu hình theo provider ID, issuer tin cậy, client ID, tham chiếu secret, callback, scope và quy tắc ánh xạ claim. Chuẩn hóa kết quả xác thực theo cặp provider và subject. Domain tài khoản kiểm soát liên kết và quyền.
- Connector tổ chức mặc định tắt ở production. Test luồng thành công, người dùng từ chối và sai issuer hoặc state. Google và Facebook có cấu hình riêng và kiểm thử tích hợp với tài khoản thử nghiệm của từng nhà cung cấp.

## Luồng xác thực chính

1. SPA yêu cầu BFF khởi tạo Authorization Code với PKCE. Identity Service xác thực bằng mật khẩu hoặc chuyển hướng sang nhà cung cấp ngoài. Identity hỗ trợ social login như OAuth2 Client, xác minh phản hồi theo giao thức của từng provider. Thực hiện PoC riêng cho Google và Facebook, bao gồm quyền truy cập ứng dụng, callback URL, email thiếu và dữ liệu định danh nhận được. Chỉ cấu hình SSO tổ chức sau khi biết giao thức. Nếu tổ chức yêu cầu SAML, đánh giá một adapter hoặc identity broker trước khi chốt.
2. BFF nhận mã thông qua callback đã đăng ký, kiểm tra state, trao đổi mã qua kênh server-to-server, xoay định danh phiên và trả cookie `HttpOnly; Secure` với chính sách SameSite đã kiểm thử cho luồng redirect. Áp dụng CSRF cho các request thay đổi trạng thái. Token không đưa vào localStorage. Nếu production buộc tách origin thì phải thiết kế và kiểm thử CORS có allowlist, cookie và CSRF riêng trước khi triển khai. [CSRF trong Spring Security](https://docs.spring.io/spring-security/reference/servlet/exploits/csrf.html)
3. Khi gọi API, BFF gửi access token có audience và scope được phê duyệt. Microservice xác minh chữ ký, issuer, audience, thời hạn và quyền. Danh tính nội bộ dùng `sub` ổn định. ID token dành cho client xác thực và không dùng thay cho access token.
4. Đăng xuất hủy phiên BFF và thu hồi authorization/refresh token nếu áp dụng theo chính sách. Access token JWT đã cấp có thể còn hiệu lực đến khi hết hạn. Nếu nghiệp vụ yêu cầu thu hồi tức thời, chốt cơ chế introspection hoặc kiểm tra thu hồi với các dịch vụ tiêu thụ trước khi nghiệm thu.

## Dữ liệu, giao dịch và triển khai

- `account` có khóa ổn định và unique index cho email/tên chuẩn hóa. `credential` lưu hash cho tài khoản cục bộ. `external_identity` đặt unique trên cặp namespace nhà cung cấp và định danh ổn định. Các vai trò và liên kết bên ngoài có audit. Chỉ triển khai liên kết khi chính sách PO đã được xác nhận.
- `verification_challenge` gắn account, mục đích, thời hạn, số lần thử và thời điểm tiêu thụ. Đề xuất dùng mã ngẫu nhiên từ bộ sinh chuẩn và lưu bộ kiểm tra có khóa phía server; quản lý khóa ngoài DB. Đăng ký ghi challenge và outbox cùng transaction; nếu payload email tạm chứa mã thì mã hóa payload và xóa sau khi hết nhu cầu gửi. Worker retry có giới hạn và xử lý email gửi trùng hoặc đến muộn. Mã phải được kiểm tra và tiêu thụ nguyên tử cùng cập nhật tài khoản.
- Kho secrets quản lý khóa ký, client secrets, thông tin DB và mail. Công bố JWKS với kế hoạch xoay khóa và thời gian chồng lấn. Trước production, kiểm tra failover Redis, sao lưu/khôi phục PostgreSQL, xử lý outbox tồn, lỗi provider và kế hoạch rollback. PB-11 và NFR-03 đến NFR-06 là cổng phát hành.

## Ánh xạ kiến trúc vào 99 nhánh

Giữ một nhánh `lesson/NN-chu-de` cho từng ngày và merge qua PR vào `master` sau khi CI qua. Bài có nghiệp vụ thì triển khai vào module production. Với bài thực hành độc lập, đặt đầu ra trong `labs/day-NN/` hoặc `docs/lessons/day-NN.md`, ngoài build/runtime production mặc định. Với Ngày 65, giữ nhánh theo yêu cầu và ghi tình trạng thiếu nguồn nếu chưa xác minh được. Mỗi PR chỉ rõ backlog/yêu cầu được phục vụ, hoặc mục tiêu học tập nếu là lab.

| Nhóm ngày | Điểm áp dụng |
|---|---|
| 02–16, 21–34 | Khởi tạo module, cấu hình, REST/validation, DB và migration. |
| 41–50 | SecurityFilterChain, tài khoản từ DB, authorization, OAuth2/OIDC, resource server. Ngày 44–46 dùng issuer/thư viện chuẩn hoặc bài lab. |
| 51–56, 63–70 | Kiểm thử, xử lý sự kiện/outbox và lỗi, tích hợp email/HTTP và quan sát hệ thống. |
| 71–80, 89–99 | Ranh giới service, gateway nếu cần, tích hợp, container, CI/CD và capstone. Áp dụng các bài còn lại qua lab theo danh sách gốc. |

Chưa tạo repo hoặc nhánh trong bước thiết kế. [Danh sách 99 ngày](../notebooklm-99-ngay-springboot.md)
