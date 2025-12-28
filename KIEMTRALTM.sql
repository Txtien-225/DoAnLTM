-- =============================================
-- Script tạo Database KIEMTRALTM (bản rút gọn)
-- Hệ thống thi trắc nghiệm - 5 bảng
-- =============================================

-- Xóa database cũ nếu tồn tại
IF EXISTS (SELECT name FROM sys.databases WHERE name = 'KIEMTRALTM')
BEGIN
    ALTER DATABASE KIEMTRALTM SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE KIEMTRALTM;
END
GO

-- Tạo database
CREATE DATABASE KIEMTRALTM;
GO

USE KIEMTRALTM;
GO

-- =============================================
-- 1. Bảng GIAOVIEN (Giáo viên ra đề)
-- =============================================
CREATE TABLE GIAOVIEN (
    MAGV        NVARCHAR(20) PRIMARY KEY,
    HOGV        NVARCHAR(50) NOT NULL,
    TENGV       NVARCHAR(50) NOT NULL,
    SODIENTHOAI NVARCHAR(15),
    EMAIL       NVARCHAR(100),
    MAKHOA      NVARCHAR(10),      -- giữ lại mã khoa dạng text, KHÔNG FK
    Username    NVARCHAR(50) NOT NULL UNIQUE,
    Password    NVARCHAR(50) NOT NULL
);
GO

-- =============================================
-- 2. Bảng MONHOC (Môn học)
-- =============================================
CREATE TABLE MONHOC (
    MAMH   NVARCHAR(10) PRIMARY KEY,
    TENMH  NVARCHAR(100) NOT NULL,
    MAKHOA NVARCHAR(10)              -- giữ lại cho đẹp dữ liệu, KHÔNG FK
);
GO

-- =============================================
-- 3. Bảng SINHVIEN (Sinh viên)
-- =============================================
CREATE TABLE SINHVIEN (
    MASV        NVARCHAR(20) PRIMARY KEY,
    HO          NVARCHAR(50) NOT NULL,
    TEN         NVARCHAR(50) NOT NULL,
    NGAYSINH    DATETIME,
    DIACHI      NVARCHAR(200),
    SODIENTHOAI NVARCHAR(15),
    EMAIL       NVARCHAR(100),
    MAKHOA      NVARCHAR(10),       -- giữ lại dạng text, KHÔNG FK
    Username    NVARCHAR(50) NOT NULL UNIQUE,
    Password    NVARCHAR(50) NOT NULL
);
GO

-- =============================================
-- 4. Bảng BODE (Bộ đề/Câu hỏi trắc nghiệm)
-- =============================================
CREATE TABLE BODE (
    CAUHOI  INT IDENTITY(1,1) PRIMARY KEY,
    MAMH    NVARCHAR(10) NOT NULL,
    MAGV    NVARCHAR(20),
    NOIDUNG NVARCHAR(500) NOT NULL,
    A       NVARCHAR(200) NOT NULL,
    B       NVARCHAR(200) NOT NULL,
    C       NVARCHAR(200) NOT NULL,
    D       NVARCHAR(200) NOT NULL,
    DAP_AN  CHAR(1) NOT NULL CHECK (DAP_AN IN ('A', 'B', 'C', 'D')),
    TRINHDO CHAR(1) NOT NULL CHECK (TRINHDO IN ('A', 'B', 'C')),
    NGAYTAO DATETIME DEFAULT GETDATE(),
    FOREIGN KEY (MAMH) REFERENCES MONHOC(MAMH),
    FOREIGN KEY (MAGV) REFERENCES GIAOVIEN(MAGV)
);
GO

-- =============================================
-- 5. Bảng BANGDIEM (Bảng điểm/Lịch sử thi)
-- =============================================
CREATE TABLE BANGDIEM (
    ID         INT IDENTITY(1,1) PRIMARY KEY,
    MASV       NVARCHAR(20) NOT NULL,
    MAMH       NVARCHAR(10) NOT NULL,
    NGAYTHI    DATETIME NOT NULL DEFAULT GETDATE(),
    DIEMTHI    INT NOT NULL CHECK (DIEMTHI >= 0 AND DIEMTHI <= 100),
    TRINHDO    CHAR(1) NOT NULL CHECK (TRINHDO IN ('A', 'B', 'C')),
    SOCAUDUNG  INT DEFAULT 0,
    TONGCAU    INT DEFAULT 20,
    FOREIGN KEY (MASV) REFERENCES SINHVIEN(MASV),
    FOREIGN KEY (MAMH) REFERENCES MONHOC(MAMH)
);
GO

-- =============================================
-- DỮ LIỆU MẪU
-- =============================================

-- Thêm Giáo viên
INSERT INTO GIAOVIEN (MAGV, HOGV, TENGV, SODIENTHOAI, EMAIL, MAKHOA, Username, Password)
VALUES 
    ('GV001', N'Nguyễn Văn', N'An', '0901234567', 'annv@school.edu.vn', 'CNTT', 'GVAN', '123456'),
    ('GV002', N'Trần Thị', N'Bình', '0902345678', 'binhtt@school.edu.vn', 'CNTT', 'GVBINH', '123456'),
    ('GV003', N'Lê Hoàng', N'Cường', '0903456789', 'cuonglh@school.edu.vn', 'DIEN', 'GVCUONG', '123456');
GO

-- Thêm Môn học
INSERT INTO MONHOC (MAMH, TENMH, MAKHOA)
VALUES 
    ('JAVA', N'Lập trình Java', 'CNTT'),
    ('CSDL', N'Cơ sở dữ liệu', 'CNTT'),
    ('MMT', N'Mạng máy tính', 'CNTT'),
    ('CTDL', N'Cấu trúc dữ liệu', 'CNTT'),
    ('DTCS', N'Điện tử cơ sở', 'DIEN');
GO

-- Thêm Sinh viên (password: 123456)
INSERT INTO SINHVIEN (MASV, HO, TEN, NGAYSINH, DIACHI, SODIENTHOAI, EMAIL, MAKHOA, Username, Password)
VALUES 
    ('SV001', N'Nguyễn Văn', N'Thanh', '2000-05-15', N'123 Đường ABC, Quận 1, TP.HCM', '0912345678', 'thanhnv@student.edu.vn', 'CNTT', 'THANH', '123456'),
    ('SV002', N'Trần Thị', N'Mai', '2001-03-20', N'456 Đường XYZ, Quận 2, TP.HCM', '0923456789', 'maitt@student.edu.vn', 'CNTT', 'MAI', '123456'),
    ('SV003', N'Lê Hoàng', N'Phát', '2000-08-10', N'789 Đường DEF, Quận 3, TP.HCM', '0934567890', 'phatlh@student.edu.vn', 'CNTT', 'PHAT', '123456'),
    ('SV004', N'Phạm Minh', N'Tuấn', '2001-12-25', N'321 Đường GHI, Quận 4, TP.HCM', '0945678901', 'tuanpm@student.edu.vn', 'DIEN', 'TUAN', '123456'),
    ('SV005', N'Hoàng Thị', N'Lan', '2000-07-08', N'654 Đường JKL, Quận 5, TP.HCM', '0956789012', 'lanht@student.edu.vn', 'CNTT', 'LAN', '123456');
GO

-- =============================================
-- CÂU HỎI MÔN JAVA - TRÌNH ĐỘ A (Cơ bản)
-- (phần này giữ nguyên như script cũ)
-- =============================================
INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO)
VALUES 
    ('JAVA', 'GV001', N'Ngôn ngữ lập trình Java được phát triển bởi công ty nào?', N'Microsoft', N'Sun Microsystems', N'Apple', N'Google', 'B', 'A'),
    ('JAVA', 'GV001', N'Từ khóa nào dùng để khai báo một class trong Java?', N'class', N'Class', N'struct', N'object', 'A', 'A'),
    ('JAVA', 'GV001', N'Kiểu dữ liệu nào dùng để lưu số nguyên trong Java?', N'float', N'double', N'int', N'string', 'C', 'A'),
    ('JAVA', 'GV001', N'Phương thức main() trong Java có kiểu trả về gì?', N'int', N'void', N'String', N'boolean', 'B', 'A'),
    ('JAVA', 'GV001', N'Cú pháp đúng để in ra màn hình trong Java là?', N'print("Hello")', N'Console.WriteLine("Hello")', N'System.out.println("Hello")', N'echo "Hello"', 'C', 'A'),
    ('JAVA', 'GV001', N'Java là ngôn ngữ lập trình thuộc loại nào?', N'Hướng đối tượng', N'Hướng thủ tục', N'Hướng hàm', N'Hướng logic', 'A', 'A'),
    ('JAVA', 'GV001', N'Đuôi file mã nguồn Java là gì?', N'.class', N'.java', N'.jar', N'.exe', 'B', 'A'),
    ('JAVA', 'GV001', N'JVM là viết tắt của?', N'Java Virtual Machine', N'Java Version Manager', N'Java Visual Mode', N'Java Variable Memory', 'A', 'A'),
    ('JAVA', 'GV001', N'Từ khóa nào dùng để tạo đối tượng mới trong Java?', N'create', N'make', N'new', N'object', 'C', 'A'),
    ('JAVA', 'GV001', N'Cú pháp đúng để khai báo biến kiểu chuỗi trong Java?', N'string name', N'String name', N'Text name', N'str name', 'B', 'A'),
    ('JAVA', 'GV002', N'Trong Java, "==" dùng để làm gì?', N'Gán giá trị', N'So sánh bằng', N'Khai báo biến', N'Cộng', 'B', 'A'),
    ('JAVA', 'GV002', N'Phương thức length() dùng để làm gì với String?', N'Đếm số từ', N'Lấy độ dài chuỗi', N'Xóa chuỗi', N'Nối chuỗi', 'B', 'A'),
    ('JAVA', 'GV002', N'Vòng lặp nào thực hiện ít nhất một lần?', N'for', N'while', N'do-while', N'foreach', 'C', 'A'),
    ('JAVA', 'GV002', N'Từ khóa break dùng để làm gì?', N'Tiếp tục vòng lặp', N'Thoát khỏi vòng lặp', N'Bắt đầu vòng lặp', N'Lặp lại', 'B', 'A'),
    ('JAVA', 'GV002', N'Khai báo mảng đúng trong Java là?', N'int arr[]', N'array int arr', N'int[] arr = array()', N'arr = [int]', 'A', 'A'),
    ('JAVA', 'GV002', N'Từ khóa static có nghĩa là gì?', N'Biến có thể thay đổi', N'Biến thuộc về class', N'Biến chỉ đọc', N'Biến toàn cục', 'B', 'A'),
    ('JAVA', 'GV002', N'Từ khóa final dùng để làm gì?', N'Kết thúc chương trình', N'Khai báo hằng số', N'Khai báo biến', N'Tạo class', 'B', 'A'),
    ('JAVA', 'GV002', N'Phương thức constructor có tên giống với?', N'Package', N'Method', N'Class', N'Object', 'C', 'A'),
    ('JAVA', 'GV002', N'Từ khóa this đại diện cho?', N'Class cha', N'Object hiện tại', N'Method hiện tại', N'Package', 'B', 'A'),
    ('JAVA', 'GV002', N'Kiểu boolean có thể nhận giá trị nào?', N'0 và 1', N'yes và no', N'true và false', N'on và off', 'C', 'A'),
    ('JAVA', 'GV001', N'Comment một dòng trong Java bắt đầu bằng?', N'#', N'//', N'--', N'/*', 'B', 'A'),
    ('JAVA', 'GV001', N'Toán tử % dùng để làm gì?', N'Chia', N'Nhân', N'Lấy phần dư', N'Lũy thừa', 'C', 'A'),
    ('JAVA', 'GV001', N'Từ khóa return dùng để làm gì?', N'Kết thúc chương trình', N'Trả về giá trị từ phương thức', N'Lặp lại', N'Gọi phương thức', 'B', 'A'),
    ('JAVA', 'GV001', N'Package trong Java dùng để làm gì?', N'Chứa biến', N'Nhóm các class liên quan', N'Tạo đối tượng', N'Chạy chương trình', 'B', 'A'),
    ('JAVA', 'GV001', N'Import dùng để làm gì trong Java?', N'Xuất dữ liệu', N'Sử dụng class từ package khác', N'Tạo package', N'Xóa class', 'B', 'A');
GO

-- =============================================
-- CÂU HỎI MÔN JAVA - TRÌNH ĐỘ B (giữ nguyên như cũ)
-- =============================================
INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO)
VALUES 
    ('JAVA', 'GV001', N'Tính kế thừa trong Java được thực hiện bằng từ khóa nào?', N'implements', N'extends', N'inherits', N'uses', 'B', 'B'),
    ('JAVA', 'GV001', N'Interface trong Java là gì?', N'Một class thông thường', N'Một abstract class hoàn toàn', N'Một object', N'Một method', 'B', 'B'),
    ('JAVA', 'GV001', N'Từ khóa nào để khai báo abstract class?', N'virtual', N'abstract', N'interface', N'static', 'B', 'B'),
    ('JAVA', 'GV001', N'Phương thức nào không thể bị override?', N'public', N'protected', N'final', N'static', 'C', 'B'),
    ('JAVA', 'GV001', N'Đa hình (Polymorphism) là gì?', N'Một class kế thừa nhiều class', N'Một method có nhiều cách thực thi', N'Một biến có nhiều giá trị', N'Một object có nhiều tên', 'B', 'B'),
    ('JAVA', 'GV001', N'Exception trong Java là gì?', N'Một lỗi cú pháp', N'Một sự kiện bất thường khi chạy', N'Một loại biến', N'Một phương thức đặc biệt', 'B', 'B'),
    ('JAVA', 'GV001', N'Từ khóa try-catch dùng để làm gì?', N'Tạo vòng lặp', N'Xử lý ngoại lệ', N'Khai báo biến', N'Tạo class', 'B', 'B'),
    ('JAVA', 'GV002', N'ArrayList khác Array ở điểm nào?', N'ArrayList có kích thước cố định', N'ArrayList có thể thay đổi kích thước', N'Array nhanh hơn ArrayList', N'Không có sự khác biệt', 'B', 'B'),
    ('JAVA', 'GV002', N'HashMap trong Java lưu trữ dữ liệu theo dạng nào?', N'Danh sách', N'Cặp key-value', N'Cây', N'Hàng đợi', 'B', 'B'),
    ('JAVA', 'GV002', N'Từ khóa super dùng để làm gì?', N'Gọi constructor của class hiện tại', N'Gọi constructor của class cha', N'Tạo đối tượng mới', N'Khai báo biến', 'B', 'B'),
    ('JAVA', 'GV002', N'Overloading là gì?', N'Định nghĩa lại phương thức từ class cha', N'Nhiều phương thức cùng tên, khác tham số', N'Tạo nhiều đối tượng', N'Kế thừa nhiều class', 'B', 'B'),
    ('JAVA', 'GV002', N'Overriding là gì?', N'Định nghĩa lại phương thức từ class cha', N'Nhiều phương thức cùng tên, khác tham số', N'Tạo nhiều đối tượng', N'Kế thừa nhiều class', 'A', 'B'),
    ('JAVA', 'GV002', N'Encapsulation là gì?', N'Đóng gói dữ liệu và phương thức', N'Kế thừa class', N'Tạo nhiều đối tượng', N'Gọi phương thức', 'A', 'B'),
    ('JAVA', 'GV002', N'Access modifier nào cho phép truy cập từ mọi nơi?', N'private', N'protected', N'public', N'default', 'C', 'B'),
    ('JAVA', 'GV002', N'Từ khóa instanceof dùng để làm gì?', N'Tạo đối tượng', N'Kiểm tra kiểu của đối tượng', N'Khai báo interface', N'Gọi constructor', 'B', 'B'),
    ('JAVA', 'GV001', N'Thread trong Java là gì?', N'Một biến toàn cục', N'Một luồng thực thi', N'Một loại exception', N'Một kiểu dữ liệu', 'B', 'B'),
    ('JAVA', 'GV001', N'Synchronized dùng để làm gì?', N'Tăng tốc chương trình', N'Đồng bộ hóa truy cập tài nguyên', N'Tạo thread mới', N'Dừng thread', 'B', 'B'),
    ('JAVA', 'GV001', N'Garbage Collection trong Java là gì?', N'Thu gom rác thực tế', N'Tự động giải phóng bộ nhớ', N'Xóa file tạm', N'Dọn dẹp code', 'B', 'B'),
    ('JAVA', 'GV001', N'StringBuilder khác String ở điểm nào?', N'StringBuilder không thể thay đổi', N'StringBuilder có thể thay đổi (mutable)', N'String nhanh hơn StringBuilder', N'Không có sự khác biệt', 'B', 'B'),
    ('JAVA', 'GV001', N'Từ khóa throws dùng để làm gì?', N'Ném một exception', N'Khai báo exception có thể xảy ra', N'Bắt exception', N'Tạo exception mới', 'B', 'B'),
    ('JAVA', 'GV002', N'Generic trong Java dùng để làm gì?', N'Tạo class đa hình', N'Tạo code có thể tái sử dụng với nhiều kiểu', N'Tạo interface', N'Tạo exception', 'B', 'B'),
    ('JAVA', 'GV002', N'Lambda expression được giới thiệu từ Java version nào?', N'Java 6', N'Java 7', N'Java 8', N'Java 11', 'C', 'B'),
    ('JAVA', 'GV002', N'Stream API trong Java 8 dùng để làm gì?', N'Đọc ghi file', N'Xử lý tập hợp dữ liệu theo cách hàm', N'Tạo thread', N'Kết nối mạng', 'B', 'B'),
    ('JAVA', 'GV002', N'Optional class dùng để làm gì?', N'Tạo biến tùy chọn', N'Xử lý giá trị có thể null', N'Tạo collection', N'Tạo stream', 'B', 'B'),
    ('JAVA', 'GV002', N'Annotation @Override dùng để làm gì?', N'Tạo method mới', N'Chỉ ra đang override method từ class cha', N'Tạo interface', N'Khai báo biến', 'B', 'B');
GO

-- =============================================
-- CÂU HỎI MÔN JAVA - TRÌNH ĐỘ C (giữ nguyên)
-- =============================================
INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO)
VALUES 
    ('JAVA', 'GV001', N'Design Pattern Singleton đảm bảo điều gì?', N'Một class có nhiều instance', N'Một class chỉ có một instance', N'Một method có nhiều cách gọi', N'Một interface có nhiều implementation', 'B', 'C'),
    ('JAVA', 'GV001', N'Factory Pattern thuộc loại pattern nào?', N'Behavioral', N'Creational', N'Structural', N'Concurrency', 'B', 'C'),
    ('JAVA', 'GV001', N'Dependency Injection là gì?', N'Tạo dependency trong class', N'Cung cấp dependency từ bên ngoài', N'Xóa dependency', N'Kế thừa dependency', 'B', 'C'),
    ('JAVA', 'GV001', N'SOLID trong OOP, chữ S đại diện cho?', N'Separation of Concerns', N'Single Responsibility Principle', N'Simple Design', N'Structured Programming', 'B', 'C'),
    ('JAVA', 'GV001', N'JPA là viết tắt của?', N'Java Persistence API', N'Java Programming Architecture', N'Java Platform Application', N'Java Package API', 'A', 'C'),
    ('JAVA', 'GV001', N'Hibernate là gì?', N'Một IDE', N'Một ORM framework', N'Một web server', N'Một testing framework', 'B', 'C'),
    ('JAVA', 'GV002', N'RESTful API tuân theo kiến trúc nào?', N'SOAP', N'GraphQL', N'Representational State Transfer', N'RPC', 'C', 'C'),
    ('JAVA', 'GV002', N'Maven và Gradle là loại công cụ gì?', N'IDE', N'Build automation tool', N'Version control', N'Testing framework', 'B', 'C'),
    ('JAVA', 'GV002', N'Spring Framework sử dụng pattern nào chủ yếu?', N'Factory', N'Singleton', N'Inversion of Control', N'Observer', 'C', 'C'),
    ('JAVA', 'GV002', N'Microservices Architecture là gì?', N'Một ứng dụng monolithic lớn', N'Nhiều service nhỏ độc lập', N'Một loại database', N'Một ngôn ngữ lập trình', 'B', 'C'),
    ('JAVA', 'GV002', N'Docker container khác với Virtual Machine như thế nào?', N'Container nặng hơn VM', N'Container chia sẻ kernel với host', N'VM nhanh hơn container', N'Không có sự khác biệt', 'B', 'C'),
    ('JAVA', 'GV002', N'Kafka trong kiến trúc phân tán dùng để làm gì?', N'Lưu trữ database', N'Message streaming platform', N'Web server', N'Load balancer', 'B', 'C'),
    ('JAVA', 'GV001', N'Unit Test khác Integration Test ở điểm nào?', N'Unit test chậm hơn', N'Unit test kiểm tra từng đơn vị riêng lẻ', N'Integration test đơn giản hơn', N'Không có sự khác biệt', 'B', 'C'),
    ('JAVA', 'GV001', N'TDD là viết tắt của?', N'Test Driven Development', N'Type Driven Design', N'Technical Design Document', N'Team Development Delivery', 'A', 'C'),
    ('JAVA', 'GV001', N'CAP theorem trong hệ thống phân tán nói về?', N'Consistency, Availability, Partition tolerance', N'Cache, API, Performance', N'Code, Architecture, Pattern', N'Concurrency, Atomicity, Persistence', 'A', 'C'),
    ('JAVA', 'GV001', N'JWT trong authentication là viết tắt của?', N'Java Web Token', N'JSON Web Token', N'JavaScript Web Technology', N'Java Websocket Transfer', 'B', 'C'),
    ('JAVA', 'GV002', N'OAuth 2.0 dùng để làm gì?', N'Mã hóa dữ liệu', N'Authorization framework', N'Tạo database', N'Testing API', 'B', 'C'),
    ('JAVA', 'GV002', N'ACID trong database transaction là gì?', N'Atomicity, Consistency, Isolation, Durability', N'Access, Create, Insert, Delete', N'Authentication, Credentials, Identity, Data', N'API, Cache, Index, Database', 'A', 'C'),
    ('JAVA', 'GV002', N'NoSQL database khác SQL database như thế nào?', N'NoSQL chỉ lưu text', N'NoSQL không có schema cứng nhắc', N'SQL nhanh hơn NoSQL', N'NoSQL không hỗ trợ query', 'B', 'C'),
    ('JAVA', 'GV002', N'Redis thường được sử dụng để làm gì?', N'Làm main database', N'Caching và session storage', N'Làm web server', N'Làm load balancer', 'B', 'C'),
    ('JAVA', 'GV001', N'GraphQL khác REST API ở điểm nào?', N'GraphQL chậm hơn REST', N'Client có thể chỉ định chính xác dữ liệu cần', N'REST linh hoạt hơn GraphQL', N'GraphQL chỉ dùng cho mobile', 'B', 'C'),
    ('JAVA', 'GV001', N'CI/CD là viết tắt của?', N'Code Integration/Code Deployment', N'Continuous Integration/Continuous Delivery', N'Container Integration/Container Deployment', N'Cloud Infrastructure/Cloud Development', 'B', 'C'),
    ('JAVA', 'GV001', N'Kubernetes dùng để làm gì?', N'Viết code Java', N'Container orchestration', N'Database management', N'Version control', 'B', 'C'),
    ('JAVA', 'GV001', N'Reactive Programming là gì?', N'Lập trình theo kiểu tuần tự', N'Lập trình với data streams và propagation of change', N'Lập trình hướng đối tượng', N'Lập trình hướng thủ tục', 'B', 'C'),
    ('JAVA', 'GV001', N'WebSocket khác HTTP ở điểm nào?', N'WebSocket là one-way communication', N'WebSocket cho phép full-duplex communication', N'HTTP nhanh hơn WebSocket', N'WebSocket chỉ dùng cho mobile', 'B', 'C');
GO

-- =============================================
-- CÂU HỎI MÔN CƠ SỞ DỮ LIỆU - TRÌNH ĐỘ A/B/C
-- (giữ nguyên như script cũ)
-- =============================================
INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO)
VALUES 
    ('CSDL', 'GV002', N'SQL là viết tắt của?', N'Structured Query Language', N'Simple Query Language', N'Standard Query Logic', N'System Query Language', 'A', 'A'),
    ('CSDL', 'GV002', N'Lệnh nào dùng để truy vấn dữ liệu?', N'INSERT', N'UPDATE', N'SELECT', N'DELETE', 'C', 'A'),
    ('CSDL', 'GV002', N'Lệnh nào dùng để thêm dữ liệu?', N'INSERT', N'UPDATE', N'SELECT', N'DELETE', 'A', 'A'),
    ('CSDL', 'GV002', N'PRIMARY KEY dùng để làm gì?', N'Khóa ngoại', N'Định danh duy nhất cho mỗi bản ghi', N'Mã hóa dữ liệu', N'Sắp xếp dữ liệu', 'B', 'A'),
    ('CSDL', 'GV002', N'FOREIGN KEY dùng để làm gì?', N'Khóa chính', N'Liên kết giữa các bảng', N'Mã hóa dữ liệu', N'Xóa dữ liệu', 'B', 'A'),
    ('CSDL', 'GV002', N'Mệnh đề WHERE dùng để làm gì?', N'Sắp xếp dữ liệu', N'Lọc dữ liệu theo điều kiện', N'Nhóm dữ liệu', N'Đếm dữ liệu', 'B', 'A'),
    ('CSDL', 'GV002', N'Mệnh đề ORDER BY dùng để làm gì?', N'Lọc dữ liệu', N'Sắp xếp kết quả', N'Nhóm dữ liệu', N'Giới hạn kết quả', 'B', 'A'),
    ('CSDL', 'GV002', N'Hàm COUNT() dùng để làm gì?', N'Tính tổng', N'Tính trung bình', N'Đếm số bản ghi', N'Tìm giá trị lớn nhất', 'C', 'A'),
    ('CSDL', 'GV002', N'Hàm SUM() dùng để làm gì?', N'Tính tổng', N'Tính trung bình', N'Đếm số bản ghi', N'Tìm giá trị lớn nhất', 'A', 'A'),
    ('CSDL', 'GV002', N'NULL trong database nghĩa là gì?', N'Giá trị 0', N'Chuỗi rỗng', N'Không có giá trị', N'Giá trị âm', 'C', 'A');
GO

INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO)
VALUES 
    ('CSDL', 'GV002', N'JOIN dùng để làm gì?', N'Xóa bảng', N'Kết hợp dữ liệu từ nhiều bảng', N'Tạo bảng mới', N'Sao chép bảng', 'B', 'B'),
    ('CSDL', 'GV002', N'INNER JOIN trả về kết quả gì?', N'Tất cả bản ghi từ bảng trái', N'Tất cả bản ghi từ bảng phải', N'Chỉ bản ghi khớp ở cả hai bảng', N'Tất cả bản ghi từ cả hai bảng', 'C', 'B'),
    ('CSDL', 'GV002', N'LEFT JOIN trả về kết quả gì?', N'Tất cả bản ghi từ bảng trái + khớp từ bảng phải', N'Chỉ bản ghi từ bảng phải', N'Chỉ bản ghi khớp', N'Không bản ghi nào', 'A', 'B'),
    ('CSDL', 'GV002', N'GROUP BY dùng để làm gì?', N'Sắp xếp dữ liệu', N'Nhóm dữ liệu theo cột', N'Lọc dữ liệu', N'Xóa dữ liệu trùng', 'B', 'B'),
    ('CSDL', 'GV002', N'HAVING khác WHERE ở điểm nào?', N'HAVING dùng với GROUP BY', N'WHERE nhanh hơn', N'HAVING không lọc được', N'Không có sự khác biệt', 'A', 'B'),
    ('CSDL', 'GV002', N'INDEX dùng để làm gì?', N'Xóa dữ liệu', N'Tăng tốc truy vấn', N'Sao lưu dữ liệu', N'Mã hóa dữ liệu', 'B', 'B'),
    ('CSDL', 'GV002', N'VIEW trong database là gì?', N'Bảng thật', N'Bảng ảo dựa trên query', N'Index', N'Stored procedure', 'B', 'B'),
    ('CSDL', 'GV002', N'Stored Procedure là gì?', N'Một bảng', N'Một tập hợp câu lệnh SQL được lưu trữ', N'Một view', N'Một index', 'B', 'B'),
    ('CSDL', 'GV002', N'Transaction là gì?', N'Một bảng', N'Một đơn vị công việc logic', N'Một view', N'Một index', 'B', 'B'),
    ('CSDL', 'GV002', N'Normalization là gì?', N'Tăng dư thừa dữ liệu', N'Giảm dư thừa dữ liệu', N'Xóa dữ liệu', N'Sao chép dữ liệu', 'B', 'B');
GO

INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO)
VALUES 
    ('CSDL', 'GV002', N'Chuẩn hóa 3NF yêu cầu gì?', N'Không có phụ thuộc bắc cầu', N'Chỉ có khóa chính', N'Không có khóa ngoại', N'Chỉ có một bảng', 'A', 'C'),
    ('CSDL', 'GV002', N'ACID trong transaction, chữ A là gì?', N'Availability', N'Atomicity', N'Authentication', N'Authorization', 'B', 'C'),
    ('CSDL', 'GV002', N'Deadlock trong database là gì?', N'Bảng bị khóa vĩnh viễn', N'Hai transaction chờ đợi lẫn nhau', N'Mất dữ liệu', N'Lỗi kết nối', 'B', 'C'),
    ('CSDL', 'GV002', N'Sharding trong database là gì?', N'Xóa dữ liệu', N'Phân tán dữ liệu theo chiều ngang', N'Sao chép dữ liệu', N'Nén dữ liệu', 'B', 'C'),
    ('CSDL', 'GV002', N'Replication trong database dùng để làm gì?', N'Xóa dữ liệu trùng', N'Sao chép dữ liệu sang server khác', N'Nén dữ liệu', N'Mã hóa dữ liệu', 'B', 'C'),
    ('CSDL', 'GV002', N'Query Optimization là gì?', N'Viết query dài hơn', N'Cải thiện hiệu suất query', N'Xóa query', N'Sao chép query', 'B', 'C'),
    ('CSDL', 'GV002', N'Execution Plan dùng để làm gì?', N'Chạy query', N'Hiển thị cách database thực thi query', N'Xóa query', N'Tạo query', 'B', 'C'),
    ('CSDL', 'GV002', N'Clustered Index khác Non-clustered Index như thế nào?', N'Clustered sắp xếp dữ liệu vật lý', N'Non-clustered nhanh hơn', N'Clustered chỉ dùng cho text', N'Không có sự khác biệt', 'A', 'C'),
    ('CSDL', 'GV002', N'Trigger trong database là gì?', N'Một bảng', N'Code tự động chạy khi có sự kiện', N'Một view', N'Một index', 'B', 'C'),
    ('CSDL', 'GV002', N'Cursor trong SQL dùng để làm gì?', N'Tạo bảng', N'Xử lý từng dòng kết quả', N'Xóa dữ liệu', N'Tạo index', 'B', 'C');
GO

-- =============================================
-- Thêm một số điểm mẫu
-- =============================================
INSERT INTO BANGDIEM (MASV, MAMH, NGAYTHI, DIEMTHI, TRINHDO, SOCAUDUNG, TONGCAU)
VALUES 
    ('SV001', 'JAVA', '2024-11-01 10:30:00', 80, 'A', 16, 20),
    ('SV001', 'JAVA', '2024-11-15 14:00:00', 60, 'B', 12, 20),
    ('SV001', 'CSDL', '2024-11-20 09:00:00', 90, 'A', 18, 20),
    ('SV002', 'JAVA', '2024-11-10 09:00:00', 100, 'A', 20, 20),
    ('SV002', 'CSDL', '2024-11-18 15:00:00', 70, 'B', 14, 20),
    ('SV003', 'JAVA', '2024-11-20 15:30:00', 40, 'C', 8, 20),
    ('SV004', 'JAVA', '2024-11-22 10:00:00', 85, 'A', 17, 20),
    ('SV005', 'CSDL', '2024-11-25 14:30:00', 75, 'B', 15, 20);
GO

-- =============================================
-- TẠO CÁC VIEW HỮU ÍCH
-- =============================================

-- View thống kê điểm sinh viên
CREATE VIEW V_THONGKE_DIEM AS
SELECT 
    sv.MASV,
    sv.HO + ' ' + sv.TEN AS HOTEN,
    mh.TENMH,
    bd.TRINHDO,
    bd.DIEMTHI,
    bd.NGAYTHI,
    bd.SOCAUDUNG,
    bd.TONGCAU
FROM SINHVIEN sv
JOIN BANGDIEM bd ON sv.MASV = bd.MASV
JOIN MONHOC mh ON bd.MAMH = mh.MAMH;
GO

-- View thống kê câu hỏi theo môn và trình độ
CREATE VIEW V_THONGKE_CAUHOI AS
SELECT 
    mh.MAMH,
    mh.TENMH,
    bd.TRINHDO,
    COUNT(*) AS SOCAUHOI
FROM BODE bd
JOIN MONHOC mh ON bd.MAMH = mh.MAMH
GROUP BY mh.MAMH, mh.TENMH, bd.TRINHDO;
GO

-- =============================================
-- Kiểm tra dữ liệu
-- =============================================
SELECT 'GIAOVIEN' AS TableName, COUNT(*) AS [SoBanGhi] FROM GIAOVIEN
UNION ALL
SELECT 'MONHOC', COUNT(*) FROM MONHOC
UNION ALL
SELECT 'SINHVIEN', COUNT(*) FROM SINHVIEN
UNION ALL
SELECT 'BODE', COUNT(*) FROM BODE
UNION ALL
SELECT 'BANGDIEM', COUNT(*) FROM BANGDIEM;
GO

-- Kiểm tra số câu hỏi theo môn và trình độ
SELECT * FROM V_THONGKE_CAUHOI ORDER BY MAMH, TRINHDO;
GO

PRINT N'';
PRINT N'========================================';
PRINT N'Database KIEMTRALTM đã được tạo thành công!';
PRINT N'========================================';
PRINT N'';
PRINT N'CẤU TRÚC: 5 BẢNG';
PRINT N'  1. GIAOVIEN    - Quản lý giáo viên ra đề';
PRINT N'  2. MONHOC      - Quản lý môn học';
PRINT N'  3. SINHVIEN    - Quản lý sinh viên';
PRINT N'  4. BODE        - Ngân hàng câu hỏi';
PRINT N'  5. BANGDIEM    - Lịch sử thi và điểm';
PRINT N'';
PRINT N'DỮ LIỆU MẪU:';
PRINT N'  - 3 Giáo viên';
PRINT N'  - 5 Môn học';
PRINT N'  - 5 Sinh viên (Username: THANH, MAI, PHAT, TUAN, LAN - Password: 123456)';
PRINT N'  - 105 Câu hỏi (JAVA: 75, CSDL: 30)';
PRINT N'  - 8 Bản ghi điểm';
PRINT N'';
GO