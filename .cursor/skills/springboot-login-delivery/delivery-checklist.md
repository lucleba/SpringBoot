# Mẫu theo dõi và kiểm tra từng bài

Tạo bảng sau trong source repo. Ghi mã commit và bằng chứng có thể kiểm tra, không ghi dữ liệu nhạy cảm.

| Ngày | Chủ đề / nguồn | Loại | PB / FR / NFR | Phụ thuộc | Nhánh | Trạng thái | Test / PR / Merge | Việc còn mở |
|---|---|---|---|---|---|---|---|---|
| 34 | Flyway | PRODUCT | PB-01, NFR-06 | 21–23 | lesson/34-flyway | READY | — | — |
| 65 | Chờ xác minh nguồn | LAB | NFR-07 | — | lesson/65-source-missing | SOURCE_MISSING | Ghi commit merge của ghi chú khi có | Nội dung bài chờ nguồn |

Dùng `READY`, `IN_PROGRESS`, `BLOCKED`, `SOURCE_MISSING`, `MERGED`. Ghi blocker theo module hoặc tiêu chí để agent sau tiếp tục phần độc lập. Nếu một bài có ghi chú đã merge nhưng nội dung chưa có, ghi cả hai dữ kiện.

## Trước merge

- Đầu ra khớp chủ đề và tiêu chí nghiệm thu. Đối chiếu các yêu cầu bị ảnh hưởng và các luồng đã merge.
- Chạy build/test thật theo các wrapper và script có trong repo, thường là `./mvnw.cmd verify` cho Java trên Windows, và các script lint/test/build của FE theo package manager và lockfile đã chọn. Ở những ngày chưa có project chạy được, xác minh đúng loại đầu ra như tài liệu hoặc lab.
- Ưu tiên test tại lớp phù hợp, thêm tích hợp PostgreSQL/Redis khi thay đổi đụng tới chúng. Kiểm thử toàn tuyến với fixture hoặc sandbox, ghi rõ phạm vi. Test fail, test bắt buộc bị bỏ qua hoặc thiếu hạ tầng thật phải được ghi đúng trạng thái. Không miễn các test áp dụng để đạt số nhánh.
- Xem diff, xử lý lỗi formatting và quét secrets. Không ghi log hoặc commit thông tin xác thực thật, dump dữ liệu và file cấu hình sản xuất.

## Merge và tiếp tục

- Push nhánh bài lên remote và tạo pull request nhắm `master` cho từng bài, kể cả lab và ghi chú thiếu nguồn. Chờ kiểm tra bắt buộc, xử lý xung đột ngay trên nhánh bài và chạy lại test. Chỉ merge bằng pull request sau khi các điều kiện của nhánh đích đạt. Nếu chưa có remote hoặc quyền tạo PR, giữ nhánh ở trạng thái chờ và ghi rõ blocker trong tracker. Không merge local hoặc push commit trực tiếp lên `master`.
- Sau khi merge PR, kiểm tra ancestry của nhánh và commit merge trên `master`. Ghi URL/ID PR, kết quả test và commit merge vào tracker. Cập nhật tracker sau merge bằng một PR riêng hoặc ghi trực tiếp trạng thái trong nhánh bài nếu quy trình tự động hỗ trợ. Giữ nhánh ngày để truy xuất lịch sử.
- Khi tiếp tục sau gián đoạn, đọc tracker và kiểm tra lại HEAD/nhánh/merge thực tế trước khi chọn ngày. Nếu phát hiện ghi `MERGED` nhưng commit chưa vào `master`, sửa bản ghi và làm rõ trạng thái trước khi tiếp tục.
