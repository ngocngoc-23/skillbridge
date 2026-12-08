# SkillBridge – Hướng dẫn chạy (Tomcat 9.0.x, JDK 17, Eclipse 2023-12, SQL Server)

## 1. Tạo CSDL
Mở SSMS → chạy lần lượt `database/01_create_db.sql`, `02_tables.sql`, `03_sample_data.sql`.
Kết quả cuối file 03: so_tin = 9, so_tin_hop_le = 7.
Lưu ý: SQL Server phải bật TCP/IP (SQL Server Configuration Manager → Protocols → TCP/IP = Enabled, cổng 1433) và Mixed Mode (đăng nhập `sa`).

## 2. Cấu hình
- `src/main/resources/db.properties`: sửa `db.user`, `db.password` (và tên instance nếu dùng SQLEXPRESS: `localhost\\SQLEXPRESS`).
- `src/main/resources/mail.properties`: mặc định `mail.devMode=true` → mã OTP in ra Console của Eclipse, không cần Gmail.
  Muốn gửi email thật: đặt `mail.devMode=false`, điền Gmail + App Password (bật xác minh 2 bước).

## 3. Mở trong Eclipse
1. Giải nén ZIP. File → Import → Maven → Existing Maven Projects → chọn thư mục `SkillBridge` → Finish (đợi Maven tải thư viện, cần Internet).
2. Window → Preferences → Server → Runtime Environments → Add → Apache Tomcat v9.0 → trỏ tới thư mục Tomcat 9.0.67, JRE = JDK 17.
3. Chuột phải dự án → Run As → Run on Server → chọn Tomcat 9 → Finish.
4. Mở http://localhost:8080/SkillBridge/ (nếu context khác, xem tab Servers → Modules).
   Nếu lỗi biên dịch JSP/servlet: Project → Properties → Java Build Path/Targeted Runtimes → tick Tomcat 9.0; rồi Maven → Update Project (Alt+F5).

## 4. Tài khoản mẫu (mật khẩu Test@1234)
| Email | Trạng thái | Kết quả mong đợi |
|---|---|---|
| an@example.com | ACTIVE, đủ kỹ năng | 100% ở "Senior Frontend Developer" |
| binh@example.com | ACTIVE, thiếu Git | 77.5% ở tin #1 (React 3/4, Git chưa khai báo) |
| chi@example.com | ACTIVE, chưa có kỹ năng | "Chưa có dữ liệu" mọi tiêu chí |
| dung@example.com | LOCKED | không đăng nhập được |
| em@example.com | PENDING | bị chuyển sang trang nhập OTP |
Mật khẩu mẫu được ứng dụng tự băm BCrypt khi Tomcat khởi động (SeedListener).

## 5. Công thức điểm
Điểm thành phần = min(mức ứng viên / mức yêu cầu, 1); điểm tổng = Σ trọng số × điểm thành phần.
Đạt: mức ≥ yêu cầu · Chưa đạt: có kỹ năng nhưng thấp hơn · Chưa có dữ liệu: chưa khai báo (khác mức 0).
Tin #7 (tổng trọng số 90%) và #8 (chưa có tiêu chí) không tính điểm; tin #9 hết hạn nên không hiển thị.

## 6. Giao diện
Giao diện bám 6 ảnh Figma (Login, Đăng ký, M01, M02, M04, M05). Phông chữ Inter/Poppins/Fraunces tải từ Google Fonts nên cần Internet (không có thì dùng phông dự phòng).
Logo, ảnh hero là SVG tự vẽ gần giống (assets/img), bạn có thể thay bằng file gốc cùng tên (logo.svg, logo-white.svg, hero.svg) hoặc đổi thẻ img sang PNG.
Các mục ngoài phạm vi (Tuyển dụng, Báo cáo, Công cụ AI, Ứng tuyển ngay, Cập nhật CV, chuông thông báo, chế độ tối) chỉ hiển thị, chưa có chức năng.
Ngành nghề trong dữ liệu mẫu: Công nghệ, Kinh doanh, Marketing (khớp các tab ở M04).
