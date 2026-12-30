# Đặc tả yêu cầu — Nền tảng đăng nhập

Nguồn phạm vi: [Product Backlog](01-product-backlog.md). MVP gồm xác minh email, đăng xuất, trang cá nhân, quyền USER/ADMIN, quên và đổi mật khẩu. Hợp đồng API và các chính sách còn mở là đề xuất triển khai.

## Tác nhân và vòng đời tài khoản

Khách chưa đăng nhập, người dùng đã xác thực, quản trị viên, nhà cung cấp danh tính ngoài, nhà cung cấp email và microservice tích hợp. Tài khoản cục bộ có hai trạng thái tối thiểu là `PENDING_EMAIL_VERIFICATION` và `ACTIVE`. Đăng ký hợp lệ tạo tài khoản ở trạng thái chờ. Xác minh thành công chuyển sang hoạt động. Quy tắc khởi tạo tài khoản từ danh tính ngoài đang chờ quyết định PO.

| Yêu cầu | Backlog | Hành vi và tiêu chí kiểm thử |
|---|---|---|
| FR-01 Đăng ký | PB-01 | Nhận email, tên người dùng và mật khẩu. Validate phía server. Áp dụng quy tắc chuẩn hóa nhất quán khi lưu và tra cứu. Đề xuất không cho ký tự `@` trong tên người dùng để phân biệt hai định danh. Ràng buộc duy nhất trong DB phải xử lý cả hai request đồng thời. Trả thông báo chung khi dữ liệu xung đột để hạn chế lộ email đã đăng ký. |
| FR-02 Xác minh email | PB-02 | Gửi mã qua email. Mã gắn với tài khoản và mục đích, có hạn dùng, giới hạn số lần thử và chỉ được dùng một lần. Đề xuất gửi lại làm mã cũ mất hiệu lực. Tiêu thụ mã và kích hoạt tài khoản trong cùng giao dịch. Kiểm thử mã sai, hết hạn, đã dùng, nhập đồng thời và email gửi chậm/thất bại. |
| FR-03 Đăng nhập cục bộ | PB-03 | Nhận một định danh và mật khẩu trong luồng xác thực. Tài khoản hoạt động đăng nhập được bằng cả email lẫn tên. Sai thông tin, tài khoản chưa kích hoạt hoặc không tồn tại đều từ chối, với thông báo công khai chung. Backend áp dụng giới hạn tần suất. |
| FR-04 Google/Facebook | PB-04 | Chuyển người dùng đến nhà cung cấp, xác thực callback và chống phát lại. Dùng định danh ổn định từ nhà cung cấp để tra cứu liên kết. Không tự động ghép tài khoản chỉ vì email trùng. Nếu thiếu liên kết, áp dụng chính sách PO đã duyệt hoặc dừng luồng với thông báo rõ ràng. Kiểm thử callback lỗi, người dùng từ chối và phiên nhà cung cấp hết hạn. |
| FR-05 Điểm tích hợp SSO tổ chức | PB-05 | Nghiệm thu MVP bằng IdP mô phỏng với luồng thành công, người dùng từ chối và callback sai issuer hoặc state. Ánh xạ danh tính theo cấu hình tin cậy. Không tự cấp ADMIN từ email hoặc claim. Cấu hình tổ chức mặc định tắt ở production và chỉ bật sau khi xác minh IdP, giao thức, callback và mapping. |
| FR-06 Phiên và hồ sơ | PB-06 | Với phiên hợp lệ, trả ID ổn định, tên người dùng, email và quyền cần cho FE. Không trả hash, mã xác nhận hoặc token. Phiên thiếu/hết hạn trả 401 ở API. Đăng xuất hủy phiên hiện tại, xóa cookie và request kế tiếp bằng phiên cũ bị từ chối. Phạm vi đăng xuất toàn bộ thiết bị/nhà cung cấp chờ PO. |
| FR-07 Phân quyền | PB-07 | Đề xuất tài khoản tự đăng ký có USER. ADMIN được cấp qua quy trình được phê duyệt, không nhận vai trò từ DTO đăng ký. Tài nguyên quản trị trả 403 với USER và chỉ cho ADMIN theo danh sách quyền được duyệt. |
| FR-08 Quên mật khẩu | PB-08 | Điểm tiếp nhận trả phản hồi giống nhau dù tài khoản tồn tại hay không. Với tài khoản đủ điều kiện, tạo challenge riêng cho đặt lại mật khẩu và gửi email. Xác nhận hợp lệ cập nhật hash và tiêu thụ challenge nguyên tử. Kiểm thử replay, mật khẩu cũ và hành vi thu hồi phiên theo chính sách được duyệt. |
| FR-09 Đổi mật khẩu | PB-09 | Yêu cầu phiên hợp lệ và xác thực lại theo chính sách. Áp dụng chính sách mật khẩu mới chung với đăng ký/đặt lại. Không cấp mật khẩu cho tài khoản chỉ dùng SSO nếu chưa có chính sách tương ứng. |
| FR-10 Tích hợp dịch vụ | PB-10 | Phân biệt danh tính người dùng với danh tính ứng dụng. Microservice kiểm tra bằng chứng xác thực, issuer, audience, thời hạn và quyền theo hợp đồng. Kiểm thử đúng/sai audience, token hết hạn và thiếu quyền. Chốt dịch vụ tiêu thụ đầu tiên và scopes trước tích hợp. |

## Hợp đồng FE–BE đề xuất

| Điểm vào | Hành vi công khai |
|---|---|
| `POST /api/v1/auth/registrations` | Nhận đăng ký. Đề xuất trả 202 với phản hồi chung cho yêu cầu hợp lệ, kể cả khi bị chặn do trùng định danh. Dữ liệu sai định dạng trả 400. |
| `POST /api/v1/auth/email-verifications/confirm` và `/resend` | Xác minh bằng email/mã hoặc yêu cầu gửi lại. Kiểm thử giới hạn tần suất và mã hết hạn. |
| `GET /api/v1/auth/login` | Điểm khởi tạo luồng OAuth/OIDC dành cho trình duyệt. BFF chuyển hướng sang Identity Service. Mật khẩu chỉ gửi vào form xác thực của Identity Service qua TLS. |
| `GET /api/v1/me` và `POST /api/v1/auth/logout` | Đọc hồ sơ của phiên hiện tại hoặc kết thúc phiên. Logout dùng POST có bảo vệ CSRF. |
| `POST /api/v1/auth/password-resets`, `/password-resets/confirm`, `/password-changes` | Khởi tạo reset, xác nhận reset, hoặc đổi mật khẩu khi đã xác thực. Cả ba thao tác thuộc MVP. |

Dùng Problem Details cho lỗi API, với mã lỗi ổn định và correlation ID. Không trả stack trace hoặc khác biệt có thể lộ tài khoản. 401 cho thiếu xác thực, 403 cho thiếu quyền hoặc yêu cầu CSRF không hợp lệ, 429 cho giới hạn tần suất. Lỗi giao thức OAuth giữ đúng định dạng của giao thức.

## Yêu cầu phi chức năng

| ID | Yêu cầu | Cách nghiệm thu |
|---|---|---|
| NFR-01 Bảo mật | TLS trên các đường kết nối production. Hash mật khẩu bằng encoder thích hợp, chống CSRF cho thao tác qua cookie, cookie an toàn, tách secrets khỏi mã nguồn. | Test từ chối thao tác CSRF thiếu token, kiểm tra cookie/security headers, quét secrets và kiểm tra cấu hình production. |
| NFR-02 Chống lạm dụng | Rate limit đăng nhập, đăng ký, gửi lại và xác minh mã/đặt lại mật khẩu. Mã không được lưu hoặc ghi log dạng rõ. | Kiểm thử burst và chạy đồng thời trên nhiều replica, kiểm tra mã dùng một lần. Ngưỡng và chính sách còn chờ duyệt. |
| NFR-03 Riêng tư và audit | Chỉ ghi dữ liệu tối thiểu về sự kiện đăng nhập, thay đổi trạng thái tài khoản và quyền. Hạn chế quyền xem audit. | Kiểm tra log ở cả nhánh thành công/thất bại. Không thấy mật khẩu, mã, token hoặc secrets. Retention chờ duyệt. |
| NFR-04 Tính tin cậy | Gửi email bất đồng bộ, theo dõi lỗi, retry có giới hạn và xử lý lặp. Dịch vụ ngoài lỗi không làm mất nhất quán trạng thái tài khoản. | Mô phỏng lỗi email, DB và nhà cung cấp, kiểm tra retry cũng như khả năng khôi phục. RPO/RTO chờ duyệt. |
| NFR-05 Hiệu năng và sẵn sàng | Đo riêng độ trễ API, độ trễ nhà cung cấp ngoài và độ trễ giao email. Đo p95, tỷ lệ lỗi và tải đồng thời. | Chạy kiểm thử tải theo bộ dữ liệu và mục tiêu được PO/vận hành chốt. Không dùng một giá trị SLA giả định làm tiêu chí chặn release. |
| NFR-06 Triển khai và bảo trì | Migration có phiên bản, hợp đồng API có version, CI kiểm tra test, secrets và build, có runbook. | Test trên DB trống và DB phiên bản trước. Có test hợp đồng FE–BE và microservice, kiểm tra phục hồi bản sao trước production. |
| NFR-07 Luồng học | Mỗi ngày có nhánh, bằng chứng kiểm thử và kết quả merge. Bài độc lập không ảnh hưởng runtime. | Đối chiếu danh sách 99 ngày, PR và kết quả CI. Ngày 65 nếu còn thiếu nguồn thì ghi trạng thái và phạm vi thay thế cần xác nhận. |

Chi tiết hiện thực trong [thiết kế kiến trúc](03-architecture.md). Trước khi ra production, phải chốt các quyết định mở ở cuối [Product Backlog](01-product-backlog.md).
