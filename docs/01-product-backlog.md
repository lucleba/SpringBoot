# Product Backlog — Nền tảng đăng nhập

## Mục tiêu và phạm vi

Cung cấp đăng ký và đăng nhập cho frontend triển khai riêng, với backend Java/Spring Boot dùng được trong môi trường production và tích hợp với các microservice khác.

- **Đã xác nhận:** frontend và backend riêng, đăng nhập bằng email hoặc tên người dùng với mật khẩu, đăng nhập qua Google/Facebook/SSO, tự đăng ký và nhận mã xác nhận qua email. Mỗi ngày học có một nhánh và merge vào `master`, kể cả bài thực hành độc lập.
- **MVP đã xác nhận:** đăng xuất, trang cá nhân, phân quyền USER/ADMIN, quên mật khẩu, đổi mật khẩu và xác minh email.
- **SSO tổ chức trong MVP:** chuẩn bị điểm tích hợp và nghiệm thu bằng IdP mô phỏng. Kết nối thật chờ thông tin nhà cung cấp và giao thức. Google và Facebook có tiêu chí nghiệm thu riêng.
- **Ngoài phạm vi đã xác nhận:** đăng nhập đa yếu tố, đa tenant, màn hình quản trị người dùng đầy đủ và chỉnh sửa hồ sơ. Chỉ đưa vào backlog khi PO yêu cầu.

## Backlog theo thứ tự triển khai đề xuất

P0 là phạm vi nghiệm thu đợt đầu. Thứ tự triển khai và giải pháp kỹ thuật là đề xuất.

| ID | Ưu tiên | User story / đầu ra | Tiêu chí nghiệm thu chính | Phụ thuộc |
|---|---|---|---|---|
| PB-01 | P0 | Người dùng tự đăng ký bằng email, tên người dùng và mật khẩu. | Tạo tài khoản chờ xác minh. Email và tên người dùng hợp lệ, định danh chuẩn hóa không trùng kể cả khi gửi đồng thời. | — |
| PB-02 | P0 | Người dùng nhận và nhập mã email để kích hoạt tài khoản. | Mã đúng kích hoạt đúng tài khoản một lần. Mã sai, hết hạn hoặc đã dùng bị từ chối. Gửi lại được kiểm soát. | PB-01 |
| PB-03 | P0 | Người dùng đăng nhập bằng email hoặc tên người dùng và mật khẩu. | Tài khoản đã xác minh đăng nhập được bằng cả hai định danh. Mật khẩu sai hoặc tài khoản chưa kích hoạt không được cấp phiên. | PB-02 |
| PB-04 | P0 | Người dùng đăng nhập bằng Google hoặc Facebook. | Kiểm thử độc lập với từng nhà cung cấp, xử lý chấp thuận, từ chối, callback lỗi và xung đột tài khoản. | Quyết định về liên kết tài khoản, tài khoản sandbox |
| PB-05 | P0 | Đội tích hợp có thể cấu hình và thử luồng SSO tổ chức. | Có điểm tích hợp cấu hình theo nhà cung cấp, mặc định tắt ở production. Kiểm thử thành công, người dùng từ chối và phản hồi sai issuer hoặc state bằng IdP mô phỏng. | Môi trường kiểm thử với IdP mô phỏng |
| PB-06 | P0 | Người dùng xem thông tin tài khoản và đăng xuất. | Xem được hồ sơ của mình khi có phiên. Đăng xuất làm phiên hiện tại mất hiệu lực. Hồ sơ không chứa dữ liệu xác thực. | PB-03 hoặc PB-04 |
| PB-07 | P0 | Hệ thống giới hạn quyền theo USER và ADMIN. | USER truy cập chức năng của mình, bị từ chối ở chức năng ADMIN. Vai trò được kiểm tra phía server. | PB-03, danh sách quyền ADMIN |
| PB-08 | P0 | Người dùng đặt lại mật khẩu khi quên. | Phản hồi công khai không tiết lộ tài khoản tồn tại. Yêu cầu hợp lệ chỉ dùng một lần, mật khẩu cũ không còn đăng nhập được. | PB-02, chính sách thu hồi phiên |
| PB-09 | P0 | Người dùng đang đăng nhập đổi mật khẩu. | Yêu cầu xác thực lại, sau khi đổi chỉ mật khẩu mới đăng nhập được. Tài khoản chỉ dùng SSO được xử lý theo chính sách đã chốt. | PB-03, PB-06 |
| PB-10 | P0 | Microservice nhận được danh tính và quyền của người gọi theo hợp đồng tích hợp. | Một dịch vụ mẫu chấp nhận thông tin xác thực đúng đối tượng và quyền, từ chối sai đối tượng, hết hạn hoặc thiếu quyền. | PB-03, PB-07 |
| PB-11 | P0 | Đội vận hành có thể triển khai, theo dõi và phục hồi hệ thống. | CI chạy test, secrets nằm ngoài repo, có cảnh báo lỗi email/đăng nhập, kiểm tra sao lưu và khôi phục trước khi phát hành. | PB-01 đến PB-10 theo phạm vi release |
| PB-12 | P0 | Học viên có lịch sử triển khai theo từng bài. | Có quy ước nhánh cho cả 99 ngày, đầu ra và bằng chứng kiểm tra theo ngày. Bài thực hành độc lập được merge cùng tài liệu hoặc mã thực hành, tách khỏi runtime production. | Danh sách bài học |

## Quyết định PO cần chốt

1. Chốt nghiệp vụ cụ thể nào ADMIN được thực hiện. Kiểm thử ranh giới USER/ADMIN thuộc MVP.
2. Trước khi kết nối SSO tổ chức thật, xác nhận IdP, giao thức và quy tắc ánh xạ tài khoản.
3. Chốt việc tạo tài khoản lần đầu qua nhà cung cấp ngoài, liên kết với tài khoản cục bộ và cách xử lý email trùng hoặc thiếu email.
4. Chốt SLA, tải dự kiến, khu vực triển khai, thời hạn lưu dữ liệu và chính sách phiên trước khi nghiệm thu production. Mã xác nhận, giới hạn thử và thời hạn phiên cần có giá trị được duyệt trước khi cấu hình production.

Xem [đặc tả BA](02-requirements.md), [thiết kế kiến trúc](03-architecture.md) và [danh sách bài học](../notebooklm-99-ngay-springboot.md).
