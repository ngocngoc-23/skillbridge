# Chương 4. THỬ NGHIỆM

## 4.1 CÁC KỊCH BẢN THỬ NGHIỆM

### 4.1.1 Môi trường thử nghiệm
Quá trình thử nghiệm hệ thống **SkillBridge** được thực hiện trên môi trường cục bộ (local) với cấu hình:
- **Ngôn ngữ & Công nghệ Backend**: Java Servlet / JSP, JSTL, JDBC.
- **Máy chủ ứng dụng (Web Server)**: Apache Tomcat 9.0.67 (`http://localhost:8080/SkillBridge`).
- **Hệ quản trị cơ sở dữ liệu**: Microsoft SQL Server (CSDL `SkillBridge`).
- **Trình duyệt kiểm thử E2E**: Chromium / Google Chrome.
- **Tài khoản kiểm thử**: `nyna8946@gmail.com` (vai trò Ứng viên - `Candidate`).

### 4.1.2 Kịch bản luồng chính của các Use Case
- **UC01 – Quản lý truy cập tài khoản**: Kiểm thử luồng đăng ký tài khoản mới và chuyển sang trang xác thực OTP (`/register` -> `/verify`), đăng nhập với tài khoản hợp lệ (`/login` -> `/home`), và đăng xuất (`/logout` -> `/login`).
- **UC04 – Xem hồ sơ và quản lý kỹ năng (thang 0–5)**: Kiểm thử xem thông tin hồ sơ ứng viên, 5 cột thống kê, thêm kỹ năng mới (mức `0`–`5`), cập nhật mức điểm và xóa kỹ năng trên `/profile?tab=skills` (đồng bộ bảng `SKILL`, `CAND_SKILL` và tính lại `MATCH_RESULT`).
- **UC05 – Tìm kiếm, lọc tin tuyển dụng và đánh giá mức độ phù hợp**: Kiểm thử tìm kiếm theo từ khóa (`Java`), lọc kết hợp ngành nghề/địa điểm/mức lương trên `/home` và `/suggest`, xem chi tiết tin (`/job?id=...`) để tính tổng `%` phù hợp và danh sách tiêu chí đạt/chưa đạt.

---

## 4.2 KẾT QUẢ THỬ NGHIỆM CÁC KỊCH BẢN

### 4.2.1 Bảng thống kê kết quả kiểm thử

| Use Case | Tên Use Case | Tổng số TC | Số Pass | Số Fail | Tỷ lệ đạt (%) |
|---|---|---:|---:|---:|---:|
| UC01 | Quản lý truy cập tài khoản | 7 | 7 | 0 | 100% |
| UC04 | Xem hồ sơ và quản lý kỹ năng (thang 0–5) | 7 | 7 | 0 | 100% |
| UC05 | Tìm kiếm, lọc tin tuyển dụng và đánh giá mức độ phù hợp | 8 | 8 | 0 | 100% |
| **Tổng cộng** | **Toàn hệ thống (UC01, UC04, UC05)** | **22** | **22** | **0** | **100%** |

### 4.2.2 Hình ảnh minh họa kết quả thử nghiệm

![Hình 4-1: Giao diện xác thực OTP sau khi đăng ký tài khoản (UC01)](test_screenshots/UC01_Login_OTP.png)
*Hình 4-1: Giao diện xác thực OTP trên trang `/verify` của UC01.*

![Hình 4-2: Thông báo lỗi ngoại lệ khi đăng ký trùng Gmail (UC01)](test_screenshots/UC01_Exception.png)
*Hình 4-2: Hệ thống báo lỗi `"Email này đã được đăng ký."` khi nhập trùng Gmail.*

![Hình 4-3: Giao diện quản lý và đánh giá kỹ năng thang 0-5 (UC04)](test_screenshots/UC04_Skills.png)
*Hình 4-3: Giao diện khai báo và cập nhật kỹ năng thang điểm 0–5 tại `/profile?tab=skills`.*

![Hình 4-4: Kiểm tra nhập liệu kỹ năng không hợp lệ (UC04)](test_screenshots/UC04_Exception.png)
*Hình 4-4: Giao diện xử lý khi người dùng bỏ trống tên kỹ năng lúc thêm mới.*

![Hình 4-5: Giao diện tìm kiếm và lọc tin tuyển dụng (UC05)](test_screenshots/UC05_Search.png)
*Hình 4-5: Kết quả tìm kiếm tin tuyển dụng với từ khóa `Java` trên trang chủ.*

![Hình 4-6: Màn hình hiển thị % phù hợp và bảng tiêu chí đạt/chưa đạt (UC05)](test_screenshots/UC05_Matching.png)
*Hình 4-6: Chi tiết tin tuyển dụng `/job?id=2` hiển thị tổng `%` phù hợp và danh sách tiêu chí kỹ năng.*

---

## 4.3 XỬ LÝ CÁC TRƯỜNG HỢP NGOẠI LỆ

| Mã TC | Use Case | Tình huống ngoại lệ / Biên / Phân quyền | Cách hệ thống phản hồi thực tế | Đánh giá |
|---|---|---|---|---|
| UC01-TC01 | UC01 | Truy cập `/profile` khi chưa đăng nhập | `AuthFilter` chặn request và chuyển hướng về `/login`. | Pass |
| UC01-TC03 | UC01 | Đăng ký bằng Gmail đã tồn tại (`nyna8946@gmail.com`) | Giữ lại ở `/register` và hiển thị `"Email này đã được đăng ký."`. | Pass |
| UC01-TC04 | UC01 | Nhập sai mã OTP (`000000`) trên `/verify` | Từ chối kích hoạt và hiển thị `"Mã xác thực không đúng."`. | Pass |
| UC01-TC05 | UC01 | Đăng nhập sai mật khẩu | Giữ lại ở `/login` và hiển thị `"Email hoặc mật khẩu không đúng."`. | Pass |
| UC04-TC06 | UC04 | Bỏ trống tên kỹ năng khi bấm `+ Thêm kỹ năng` | Hiển thị cảnh báo `"Vui lòng nhập tên kỹ năng muốn thêm."`, không thêm dữ liệu rỗng. | Pass |
| UC04-TC07 | UC04 | Gửi điểm kỹ năng ngoài khoảng `0`–`5` (`-1`, `6`, `"abc"`) | `ProfileServlet.parseLevelOrBadRequest` từ chối với HTTP `400 Bad Request`. | Pass |
| UC05-TC02 | UC05 | Tìm kiếm từ khóa không có kết quả (`XYZKhongTonTai999`) | Không lỗi; hiển thị `"Hiện chưa có tin tuyển dụng."`. | Pass |
| UC05-TC05 / TC06 | UC05 | Đối sánh khi thiếu kỹ năng hoặc hồ sơ kỹ năng trống | Không lỗi; hiển thị `0%` (`"Cần cải thiện"`) và đánh dấu `Chưa có dữ liệu` cho từng tiêu chí thiếu. | Pass |
