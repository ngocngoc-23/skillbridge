USE SkillBridge;
GO
-- Mat khau tai khoan mau: Test@1234. Cot password_hash = 'SEED' se duoc ung dung tu dong
-- thay bang ma BCrypt khi Tomcat khoi dong (SeedListener).
INSERT INTO ACCOUNT(email,password_hash,role,status) VALUES
 ('an@example.com',  'SEED','CANDIDATE','ACTIVE'),
 ('binh@example.com','SEED','CANDIDATE','ACTIVE'),
 ('chi@example.com', 'SEED','CANDIDATE','ACTIVE'),
 ('dung@example.com','SEED','CANDIDATE','LOCKED'),
 ('em@example.com',  'SEED','CANDIDATE','PENDING');
INSERT INTO CANDIDATE(account_id,full_name,major) VALUES
 (1,N'Nguyễn Thị Minh Anh',N'Công nghệ thông tin'),(2,N'Trần Thị Bình',N'Công nghệ thông tin'),
 (3,N'Lê Minh Chi',N'Khoa học dữ liệu'),(4,N'Phạm Dũng',N'Marketing'),(5,N'Hoàng Em',N'Kinh tế');

INSERT INTO INDUSTRY(name) VALUES (N'Công nghệ'),(N'Kinh doanh'),(N'Marketing');
INSERT INTO LOCATION(name) VALUES (N'Hà Nội'),(N'TP. Hồ Chí Minh'),(N'Đà Nẵng');
INSERT INTO COMPANY(name,is_verified) VALUES (N'FPT Software',1),(N'Viettel',1),(N'Samsung Vietnam',1);
INSERT INTO SKILL(name) VALUES ('React'),('JavaScript'),('HTML/CSS'),('Git'),('TypeScript'),   -- 1..5
 ('Java'),('SQL'),('Spring Boot'),('Python'),('Excel'),(N'Giao tiếp'),('SEO');                     -- 6..12

-- Tin: (company, industry, location, ...)
INSERT INTO JOB(company_id,industry_id,location_id,title,description,requirements,benefits,work_address,work_type,salary_min,salary_max,is_negotiable,deadline,status) VALUES
 (1,1,1,N'Senior Frontend Developer',N'Xây dựng và phát triển giao diện người dùng cho các ứng dụng web quy mô lớn bằng ReactJS/Next.js.
Tối ưu hóa hiệu năng ứng dụng, đảm bảo tốc độ tải trang nhanh và trải nghiệm mượt mà.
Phối hợp chặt chẽ với đội ngũ UI/UX Designer và Backend Developers để hoàn thiện sản phẩm.
Tham gia nghiên cứu, đề xuất các công nghệ mới và cải tiến quy trình phát triển frontend.',
N'Có tối thiểu từ 3-4 năm kinh nghiệm làm việc với lập trình Frontend (HTML, CSS, JavaScript, TypeScript).
Thành thạo một trong các framework hiện đại như ReactJS, VueJS hoặc Angular.
Am hiểu sâu về Responsive Design, Cross-browser compatibility và tối ưu SEO.
Có tinh thần trách nhiệm cao, kỹ năng làm việc nhóm tốt và chủ động trong công việc.',
N'Thưởng tháng 13, bảo hiểm sức khỏe.
Môi trường làm việc quốc tế, được đào tạo thường xuyên.',N'Khu CNC Hòa Lạc, Hà Nội',N'Toàn thời gian',25,40,0,DATEADD(DAY,5,CAST(GETDATE() AS DATE)),'OPEN'),   --1
 (2,1,1,N'Java Backend Developer',N'Xây dựng dịch vụ backend cho hệ thống viễn thông.',N'Java, Spring Boot, SQL.',N'Lương cạnh tranh, đào tạo nội bộ.',N'Cầu Giấy, Hà Nội',N'Toàn thời gian',15,25,0,DATEADD(DAY,20,CAST(GETDATE() AS DATE)),'OPEN'),  --2
 (3,1,2,N'Data Analyst Intern',N'Phân tích dữ liệu bán hàng.',N'Python, SQL, Excel cơ bản.',N'Hỗ trợ ăn trưa, cơ hội lên chính thức.',N'Quận 9, TP.HCM',N'Thực tập',6,10,0,DATEADD(DAY,15,CAST(GETDATE() AS DATE)),'OPEN'),  --3
 (1,1,3,N'Junior Frontend Developer',N'Làm việc cùng team UI.',N'JavaScript, HTML/CSS, Git.',N'Mentor 1-1.',N'Đà Nẵng',N'Toàn thời gian',10,15,0,DATEADD(DAY,30,CAST(GETDATE() AS DATE)),'OPEN'),  --4
 (3,1,2,N'Fullstack Developer',N'Phát triển sản phẩm nội bộ.',N'React, Java, SQL, Git.',N'Thỏa thuận theo năng lực.',N'Quận 1, TP.HCM',N'Toàn thời gian',NULL,NULL,1,DATEADD(DAY,25,CAST(GETDATE() AS DATE)),'OPEN'),  --5
 (2,1,2,N'Senior Frontend Developer',N'Dự án nền tảng số.',N'React, JavaScript, TypeScript.',N'Thưởng dự án.',N'Quận 7, TP.HCM',N'Toàn thời gian',30,40,0,DATEADD(DAY,12,CAST(GETDATE() AS DATE)),'OPEN'),  --6
 (3,3,2,N'Nhân viên Marketing',N'Tin có tổng trọng số 90% (không hợp lệ).',N'SEO, giao tiếp.',N'',N'TP.HCM',N'Toàn thời gian',8,12,0,DATEADD(DAY,10,CAST(GETDATE() AS DATE)),'OPEN'),  --7
 (1,2,1,N'Nhân viên Kinh doanh',N'Tin chưa có tiêu chí.',N'Giao tiếp tốt.',N'',N'Hà Nội',N'Toàn thời gian',8,15,0,DATEADD(DAY,10,CAST(GETDATE() AS DATE)),'OPEN'),  --8
 (2,1,1,N'Kiểm thử phần mềm (đã hết hạn)',N'Tin đã hết hạn nên không hiện.',N'SQL.',N'',N'Hà Nội',N'Toàn thời gian',10,15,0,DATEADD(DAY,-3,CAST(GETDATE() AS DATE)),'OPEN');   --9

-- Tieu chi (job, skill, level, weight)  - version 1
INSERT INTO CRITERION(job_id,skill_id,required_level,weight) VALUES
 (1,1,4,30),(1,2,4,25),(1,3,3,20),(1,4,3,15),(1,5,3,10),
 (2,6,4,40),(2,8,3,30),(2,7,3,20),(2,4,3,10),
 (3,9,3,40),(3,7,3,40),(3,10,3,20),
 (4,2,3,40),(4,3,3,40),(4,4,2,20),
 (5,1,3,30),(5,6,3,30),(5,7,3,20),(5,4,3,20),
 (6,1,4,35),(6,2,4,30),(6,5,3,20),(6,4,3,15),
 (7,12,4,50),(7,11,3,40),
 (9,7,3,100);

-- Ky nang ung vien (khong co dong = chua co du lieu)
INSERT INTO CAND_SKILL VALUES
 (1,1,5),(1,2,5),(1,3,4),(1,4,4),(1,5,4),(1,6,4),(1,7,3),(1,8,3),
 (2,1,3),(2,2,4),(2,3,3),(2,5,3),(2,7,2);   -- Binh: thieu Git
GO
SELECT COUNT(*) AS so_tin, SUM(v.is_valid) AS so_tin_hop_le FROM VW_JOB_WEIGHT_CHECK v;  -- ky vong 9 / 7 (tin 1-6 va 9 hop le)
GO
