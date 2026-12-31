---
name: springboot-login-delivery
description: Builds and resumes the Java Spring Boot login platform from the approved PO, BA and architecture documents. Use when asked to implement or verify the login source in D:/Source/SpringBoot, or deliver a lesson branch and merge it into master.
---

# Spring Boot Login Delivery

## 1. Đọc đầu vào và kiểm tra workspace

1. Chỉ thực thi source khi người dùng yêu cầu triển khai. Xác định thư mục đích `D:/Source/SpringBoot`, quyền ghi và các chỉ dẫn ở đó. Kiểm tra `git status --short --branch`, thư mục gốc repo, nhánh, lịch sử, remote, CI và toolchain trước khi sửa. Khi đích chưa có Git, chỉ khởi tạo repo local nhánh `master` nếu thư mục đích không nằm trong repo khác và không có xung đột với dữ liệu hiện hữu. Bảo toàn working tree và lịch sử người dùng.
2. Đọc lần lượt `docs/01-product-backlog.md`, `docs/02-requirements.md`, `docs/03-architecture.md`, `notebooklm-99-ngay-springboot.md`. Dùng các bản đọc được trong source repo, đối chiếu bản gốc trong `D:/SpringBoot` khi có. Với khác biệt ảnh hưởng phạm vi hoặc nghiệm thu, đối chiếu xác nhận mới nhất và ghi quyết định/việc cần hỏi. Dùng `java-springboot` khi skill đó khả dụng.
3. Giữ ranh giới Frontend, Web BFF, Identity Service, microservice mẫu và hạ tầng theo tài liệu. Chọn phiên bản tương thích và còn hỗ trợ dựa trên tài liệu chính thức, pin trong build/lockfile và ghi quyết định. Giữ connector SSO tổ chức tắt ở production. Dùng IdP mô phỏng để nghiệm thu phần đã xác nhận và giữ kiểm thử Google/Facebook thật ở trạng thái chờ cho đến khi có sandbox.

## 2. Lập và tiếp tục kế hoạch

Tạo `docs/delivery/lesson-tracker.md` với 99 hàng, theo [mẫu và quy trình merge](delivery-checklist.md). Vạch mốc theo phụ thuộc, liên kết PB → FR/NFR → test → nhánh. Giữ số ngày và chủ đề nguồn, kể cả khi phải làm một bài phụ thuộc trước. Khi một tính năng trải qua nhiều ngày, chia thành các thay đổi nhỏ có thể merge và chạy. Chuẩn bị backlog triển khai và cập nhật trạng thái ngay trong mỗi bài.

- Nếu tài liệu thiếu yêu cầu hoặc có nhiều cách hiểu ảnh hưởng luồng người dùng, kết quả nghiệm thu, dữ liệu hoặc bảo mật production, gom câu hỏi và ghi `BLOCKED` cho đúng mục. Tiếp tục các phần độc lập. Phân biệt các quyết định kỹ thuật có thể đảo ngược với chính sách cần PO duyệt.
- Các quyết định mở hiện gồm quyền nghiệp vụ ADMIN, liên kết danh tính trùng email, thu hồi phiên/token, nhà cung cấp SSO tổ chức thật, SLA và tham số bảo mật production. Chỉ dùng giả lập/cấu hình kiểm thử rõ ràng khi chưa có thông tin; từ chối mặc định khi cấu hình production bắt buộc bị thiếu.
- Nhánh thực hành có mục tiêu và cách chạy độc lập. Bài 65 chưa có nguồn thì tạo nhánh và merge ghi chú thiếu nguồn, giữ theo dõi là `SOURCE_MISSING` cho phần học. Không suy diễn nội dung hoặc tính là đã triển khai bài.

## 3. Thực hiện cho tới mốc được giao

1. Chọn ngày sẵn sàng có phụ thuộc đã merge. Đối chiếu tracker với `git branch --list`, lịch sử merge và test. Nếu nhánh đã tồn tại, tiếp tục từ trạng thái thật; tránh gửi lại hoặc merge lại kết quả đã có.
2. Tạo nhánh từ `master` theo mẫu `lesson/NN-chu-de`. Ghi tài liệu kiểm chứng, viết lát cắt nhỏ đi qua các module cần thiết và thêm test cho tiêu chí nghiệm thu. Dùng nguồn bài học liên quan và tài liệu dự án. Bài lab phải độc lập với dependency và khởi động production.
3. Dùng Spring Security cho xác thực, phân quyền, CSRF và tích hợp OAuth/OIDC. Giữ token phía server theo kiến trúc BFF, dùng TLS/cookie phù hợp với production. Đăng ký và reset kiểm thử phản hồi đồng nhất, mã một lần/hết hạn, thu hồi theo chính sách và các trường hợp đồng thời. Kiểm thử audience, issuer, hết hạn và quyền ở microservice. Giữ mật khẩu, mã, token và secrets ngoài log và repository.
4. Chạy test đúng cấp độ, xem diff và chỉ stage file thuộc bài. Push nhánh bài lên remote, tạo pull request nhắm `master`, chờ các kiểm tra bắt buộc và merge từ pull request. Ghi URL/ID pull request cùng commit merge, so khớp tracker với `master` sau merge. Áp dụng [quy trình merge](delivery-checklist.md). Tiếp tục bài độc lập kế tiếp cho đến khi đạt mốc hoặc mọi việc còn lại đều bị chặn.

## 4. Báo cáo và nghiệm thu

Báo cáo số ngày đã merge, bài lab, bài thiếu nguồn, mục bị chặn, đường dẫn bằng chứng và lệnh test thực sự đã chạy. Tách kết quả local, sandbox và production. Một nhánh học đã merge vẫn có thể có tiêu chí tích hợp thật đang chờ. Kết luận bàn giao MVP khi đủ PB/FR/NFR đã xác nhận, luồng FE–BFF–Identity–microservice chạy được theo hợp đồng, và các giới hạn production đã được giải quyết hoặc được PO duyệt rõ ràng.
