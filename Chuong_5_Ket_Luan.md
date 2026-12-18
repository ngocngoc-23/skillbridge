# Chương 5. KẾT LUẬN

> **Lưu ý định dạng theo quy định Khoa CNTT (ĐH Công nghệ Sài Gòn) khi đưa vào Word (`.docx`)**:
> - **Khổ giấy & Lề**: A4; Top `2 cm`, Bottom `2 cm`, Left `3 cm`, Right `2 cm`.
> - **Font chung**: Times New Roman, cỡ `13 pt`, khoảng cách đoạn `Before: 6 pt`, `After: 0 pt`, giãn dòng `Multiple 1.3`.
> - **Tiêu đề cấp 1**: `Chương 5.` (thường, không đậm) + `KẾT LUẬN` (in hoa, in đậm, cỡ `24 pt`, canh lề phải).
> - **Tiêu đề cấp 2** (`5.1`, `5.2`, `5.3`, `5.4`, `5.5`): cỡ `15 pt`, in hoa, in đậm.
> - **Tiêu đề cấp 3** (`5.1.1`, `5.1.2`, `5.1.3`): cỡ `14 pt`, chữ thường, in đậm.
> - **Header / Footer**: Trang đầu chương không đặt Header; các trang sau đặt Header `Chương 5. KẾT LUẬN` (in nghiêng, in hoa, `13 pt`). Footer đặt tên đề tài in nghiêng, in hoa (`13 pt`) và số trang canh phải.

---

## 5.1 KẾT QUẢ ĐẠT ĐƯỢC

Đề tài **“Hệ thống kết nối ứng viên với doanh nghiệp theo năng lực thực tế”** đã hoàn thành phần phân tích, thiết kế đầy đủ cho toàn bộ hệ thống và hiện thực, kiểm thử một module cốt lõi được chọn để trình diễn. Các kết quả cụ thể như sau.

### 5.1.1 Về phân tích và thiết kế
- Khảo sát bảy nền tảng tuyển dụng (LinkedIn, Indeed, TopCV, VietnamWorks, CareerViet, ITviec, Glints) để xác định hướng kế thừa và điểm khác biệt: chuẩn hóa năng lực thực tế bằng kỹ năng mức `0–5`, tiêu chí có trọng số do doanh nghiệp thiết lập và kết quả đối sánh có thể giải thích.
- Phân tích yêu cầu gồm 16 yêu cầu chức năng (`FR-01` đến `FR-16`) và 12 yêu cầu phi chức năng (`NFR01` đến `NFR12`), các quy trình nghiệp vụ cho ba nhóm người dùng (Ứng viên, Doanh nghiệp, Quản trị viên) và nguyên tắc nghiệp vụ AI (AI chỉ hỗ trợ, không tự quyết định tuyển dụng, không tự gửi email, không tự nộp đơn).
- Thiết kế 16 Use Case (`UC01–UC16`) kèm sơ đồ Use Case chi tiết và bảng đặc tả, 26 sơ đồ tuần tự, 11 màn hình (`M01–M11`), 5 báo biểu (`BC01–BC05`) và mô hình dữ liệu gồm bốn nhóm thực thể: tài khoản và hồ sơ; tuyển dụng và tiêu chí; ứng tuyển và kết quả đối sánh; thông báo và nhật ký.

### 5.1.2 Về hiện thực
Hệ thống **SkillBridge** được xây dựng bằng Java (Servlet/JSP, JSTL), JDBC, Apache Tomcat 9 và Microsoft SQL Server, tổ chức theo mô hình nhiều lớp gồm bộ lọc và điều khiển (`filter`, `controller`), nghiệp vụ (`service`), truy cập dữ liệu (`dao`), mô hình (`model`) và tiện ích (`util`). Cấu hình cơ sở dữ liệu và thư được tách khỏi mã nguồn trong các tệp `db.properties` và `mail.properties`. Phần hiện thực gồm:

- **UC01 – Quản lý truy cập tài khoản**: đăng ký tài khoản ứng viên, xác thực email bằng OTP 6 số (băm BCrypt, hiệu lực 10 phút, tối đa 5 lần nhập sai, có gửi lại mã), đăng nhập, đăng xuất, quên và đặt lại mật khẩu bằng OTP; phân biệt các trạng thái `ACTIVE`, `PENDING`, `LOCKED`.
- **UC04 – Hồ sơ năng lực & việc làm đã lưu**: khai báo mức thành thạo kỹ năng theo thang `0–5` (phân biệt khai báo mức `0` với chưa khai báo), quản lý kinh nghiệm/dự án (`CANDIDATE_EXPERIENCE`), chứng chỉ (`CANDIDATE_CERTIFICATE`), lưu/bỏ lưu tin tuyển dụng (`SAVED_JOB`) và thống kê hồ sơ 5 chỉ số thực tế từ cơ sở dữ liệu.
- **UC05 – Tìm kiếm và đánh giá mức độ phù hợp**: tìm kiếm theo từ khóa (tiêu đề, hình thức làm việc, công ty, tên kỹ năng), lọc theo ngành, địa điểm, khoảng lương và kỹ năng, phân trang; trang chi tiết tin hiển thị mức độ phù hợp và bảng tiêu chí *Đạt / Chưa đạt / Chưa có dữ liệu* cùng mức yêu cầu và trọng số; trang gợi ý việc làm sắp xếp theo điểm giảm dần.

Module đối sánh tính điểm theo quy tắc xác định: điểm thành phần bằng $\min(\text{mức ứng viên} / \text{mức yêu cầu}, 1)$, điểm tổng bằng tổng trọng số nhân điểm thành phần, tin có tổng trọng số khác `100%` hoặc chưa có tiêu chí thì không tính điểm. Kết quả được lưu kèm phiên bản tiêu chí vào `MATCH_RESULT` để đối chiếu.

Về bảo mật, hệ thống băm mật khẩu bằng BCrypt, kiểm tra mã CSRF cho mọi yêu cầu `POST`, bắt buộc đăng nhập cho các trang nghiệp vụ (`AuthFilter`), dùng `PreparedStatement` chống SQL Injection, mã hóa dữ liệu khi hiển thị (`<c:out>`) để chống XSS, đặt cookie phiên `HttpOnly` và tạo phiên mới sau khi đăng nhập.

### 5.1.3 Về kiểm thử
Chương 4 đã xây dựng và thực thi kiểm thử E2E trên trình duyệt cho cả 3 Use Case hiện thực (**UC01**: 7 kịch bản, **UC04**: 7 kịch bản, **UC05**: 8 kịch bản) với **22/22 kịch bản đạt (100% Pass)**, bao gồm các luồng chính, giá trị biên (điểm `0–5`), phân quyền (`AuthFilter`) và xử lý ngoại lệ (trùng Gmail, sai OTP, sai mật khẩu, bỏ trống kỹ năng, tìm kiếm không kết quả, thiếu kỹ năng khi đối sánh).

---

## 5.2 ĐỐI CHIẾU VỚI MỤC TIÊU VÀ YÊU CẦU ĐỀ RA

Bảng đối chiếu kết quả với các yêu cầu chức năng (dựa theo Mục 1.4):

| Mã | Chức năng | UC | Mức độ | Ghi chú |
|---|---|---|---|---|
| FR-01 | Quản lý truy cập tài khoản | UC01 | Đã hiện thực | Đăng ký, OTP, đăng nhập, đăng xuất, quên mật khẩu cho Ứng viên; chưa có đăng ký Doanh nghiệp |
| FR-02 | Quản lý tài khoản cá nhân | UC02 | Một phần | Lưu thông tin cá nhân, kinh nghiệm/dự án, chứng chỉ, tin đã lưu vào CSDL; chưa có nhật ký hoạt động |
| FR-03 | Xem thông báo hệ thống | UC03 | Thiết kế | Biểu tượng chuông chưa hoạt động |
| FR-04 | Quản lý hồ sơ năng lực và CV | UC04 | Một phần | Kỹ năng `0–5`, kinh nghiệm, chứng chỉ đã lưu CSDL; chưa quản lý nhiều phiên bản CV |
| FR-05 | Tìm kiếm và đánh giá mức độ phù hợp | UC05 | Đã hiện thực | Tìm kiếm, lọc, tính điểm, giải thích theo tiêu chí, gợi ý |
| FR-06 | Quản lý quá trình ứng tuyển | UC06 | Thiết kế | Nút “Ứng tuyển ngay” thông báo ngoài phạm vi |
| FR-07 | Trợ lý AI hỗ trợ tuyển dụng | UC07 | Thiết kế | Chưa tích hợp API AI |
| FR-08 – FR-12 | Nhóm chức năng Doanh nghiệp | UC08 – UC12 | Thiết kế | Xác minh, tin và tiêu chí, tìm ứng viên, xử lý hồ sơ, thống kê |
| FR-13 – FR-16 | Nhóm chức năng Quản trị viên | UC13 – UC16 | Thiết kế | Tài khoản, xác minh, danh mục, giám sát |

*Bảng 5-1: Đối chiếu yêu cầu chức năng với mức độ thực hiện*

Đối với yêu cầu phi chức năng ở Mục 1.4.2, các tiêu chí **Bảo vệ mật khẩu (BCrypt + OTP)**, **Khả năng bảo trì (tách lớp)** và **Tính giải thích (hiển thị chi tiết tiêu chí & trọng số)** đã đạt; các tiêu chí **Phân quyền**, **Toàn vẹn dữ liệu**, **Độ tin cậy email** và **Tính dễ sử dụng** đạt một phần; các tiêu chí **Hiệu năng trên dữ liệu lớn**, **An toàn API AI** và **Quyền riêng tư phân hệ Doanh nghiệp** thuộc phần thiết kế hoặc chưa đo tải.

---

## 5.3 CÁC VẤN ĐỀ CÒN TỒN ĐỌNG (HẠN CHẾ)
- Phạm vi hiện thực tập trung ở phân hệ Ứng viên (`UC01`, `UC04`, `UC05`); chưa có phân hệ Doanh nghiệp và Quản trị viên.
- Chưa tích hợp trợ lý AI, chưa có quy trình ứng tuyển (`UC06`), quản lý nhiều CV và thông báo thời gian thực.
- Điểm phù hợp hiện dựa trên mức kỹ năng tự khai báo của ứng viên, chưa có cơ chế xác thực năng lực qua bài kiểm tra.
- Chưa có cơ chế giới hạn số lần đăng nhập sai liên tiếp và chưa đo hiệu năng tải trên tập dữ liệu lớn (10.000+ tin/hồ sơ).

---

## 5.4 HƯỚNG PHÁT TRIỂN (MỞ RỘNG)
- **Giai đoạn 1 – Hoàn thiện phân hệ Ứng viên**: hoàn thiện quản lý nhiều CV và quy trình ứng tuyển (`UC06`), lưu bản chụp năng lực tại thời điểm nộp và lịch sử trạng thái.
- **Giai đoạn 2 – Xây dựng phân hệ Doanh nghiệp**: đăng ký và xác minh doanh nghiệp, quản lý tin và bộ tiêu chí có trọng số, tìm kiếm/xếp hạng ứng viên và gửi email phản hồi.
- **Giai đoạn 3 – Xây dựng phân hệ Quản trị viên**: quản lý tài khoản, xác minh doanh nghiệp, danh mục, kiểm duyệt tin và bảng điều khiển thống kê.
- **Giai đoạn 4 – Tích hợp trợ lý AI & mở rộng chất lượng**: tích hợp API AI hỗ trợ tạo/cải thiện CV và giải thích kết quả đối sánh; bổ sung kiểm thử tải cho `NFR04`, `NFR05` và cơ chế xác thực năng lực thực tế.

---

## 5.5 LỜI KẾT
Qua đề tài, nhóm đã vận dụng quy trình phân tích, thiết kế và xây dựng một ứng dụng web theo hướng đánh giá năng lực thực tế: từ khảo sát hệ thống tương tự, đặc tả Use Case, thiết kế dữ liệu và giao diện, đến hiện thực module đối sánh năng lực và kiểm thử E2E. Kết quả quan trọng nhất là cách chấm độ phù hợp minh bạch, có thể kiểm tra lại và giải thích được theo từng tiêu chí, làm nền tảng để tiếp tục phát triển đầy đủ các phân hệ còn lại trong các giai đoạn tiếp theo.
