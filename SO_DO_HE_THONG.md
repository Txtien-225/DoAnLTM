# Sơ đồ hệ thống - Hệ thống thi trắc nghiệm

## 1. Use Case Diagram (Sơ đồ Use Case)

```mermaid
graph TB
    subgraph "Hệ thống thi trắc nghiệm"
        UC1[Kết nối Server]
        UC2[Đăng nhập]
        UC3[Đăng ký tài khoản]
        UC4[Làm bài thi]
        UC5[Xem lịch sử thi]
        UC6[Xem bảng xếp hạng]
        UC7[Thêm câu hỏi]
        UC8[Xem thống kê]
    end
    
    subgraph "Người dùng"
        SV[Sinh viên]
        GV[Giáo viên]
    end
    
    SV --> UC1
    SV --> UC2
    SV --> UC3
    SV --> UC4
    SV --> UC5
    SV --> UC6
    
    GV --> UC1
    GV --> UC2
    GV --> UC7
    GV --> UC8
```

## 2. Sequence Diagrams (Sơ đồ tuần tự)

### 2.1. Luồng kết nối Server

```mermaid
sequenceDiagram
    participant C as Client<br/>(FormSignIn)
    participant S as Server
    participant DB as SQL Server
    
    C->>S: Kết nối Socket (IP, Port)
    C->>S: "testconnection" + sqlUser + sqlPass
    S->>DB: Test connection với credentials
    DB-->>S: Kết quả kết nối
    S->>S: Lưu sqlUser, sqlPass vào MyConnection
    S-->>C: "SUCCESS" hoặc "FAILED"
    C->>C: Enable/Disable nút Đăng nhập
```

### 2.2. Luồng đăng nhập

```mermaid
sequenceDiagram
    participant C as Client<br/>(FormSignIn)
    participant S as Server
    participant DB as SQL Server
    
    C->>S: Kết nối Socket
    C->>S: "signin" + username + password
    S->>DB: SELECT FROM SINHVIEN WHERE Username=?
    alt Tìm thấy sinh viên
        DB-->>S: Dữ liệu sinh viên
        S->>DB: SELECT lịch sử thi (BANGDIEM)
        DB-->>S: Danh sách Record
        S->>S: Tạo Student object + Records
    else Không tìm thấy
        S->>DB: SELECT FROM GIAOVIEN WHERE Username=?
        alt Tìm thấy giáo viên
            DB-->>S: Dữ liệu giáo viên
            S->>S: Tạo Student object (MAGV)
        else Không tìm thấy
            S->>S: Student = null
        end
    end
    S-->>C: Student object (hoặc null)
    alt Student != null
        alt MASV startsWith "GV"
            C->>C: Mở FormTeacher
        else MASV startsWith "SV"
            C->>C: Mở FormBeginTest
        end
    else Student == null
        C->>C: Hiển thị lỗi "Sai tên đăng nhập hoặc mật khẩu"
    end
```

### 2.3. Luồng đăng ký tài khoản

```mermaid
sequenceDiagram
    participant C as Client<br/>(FormRegister)
    participant S as Server
    participant DB as SQL Server
    
    C->>C: Validate dữ liệu (họ tên, password match)
    C->>C: Tách họ/tên, format ngày sinh
    C->>S: Kết nối Socket
    C->>S: "register" + ho + ten + dobStr + diachi + phone + email + maKhoa + username + password
    S->>DB: SELECT kiểm tra username đã tồn tại?
    alt Username đã tồn tại
        DB-->>S: Có kết quả
        S-->>C: "EXISTS"
        C->>C: Hiển thị lỗi "Username đã tồn tại"
    else Username chưa tồn tại
        S->>DB: SELECT MAX(MASV) để tạo mã mới
        DB-->>S: MASV cuối cùng (VD: SV005)
        S->>S: Tạo MASV mới (VD: SV006)
        S->>DB: INSERT INTO SINHVIEN (MASV, HO, TEN, ...)
        alt INSERT thành công
            DB-->>S: result > 0
            S-->>C: "SUCCESS"
            C->>C: Hiển thị thông báo thành công, đóng form
        else INSERT thất bại
            DB-->>S: result <= 0
            S-->>C: "FAILED"
            C->>C: Hiển thị lỗi "Đăng ký thất bại"
        end
    end
```

### 2.4. Luồng làm bài thi

```mermaid
sequenceDiagram
    participant C as Client<br/>(FormBeginTest)
    participant S as Server
    participant DB as SQL Server
    participant T as FormTest
    
    C->>C: Chọn trình độ (A/B/C)
    C->>S: Kết nối Socket
    C->>S: "gettest" + level
    S->>DB: SELECT TOP 10 * FROM BODE WHERE TRINHDO=? AND MAMH='JAVA' ORDER BY NEWID()
    DB-->>S: 10 câu hỏi ngẫu nhiên
    S->>S: Tạo Exam object với MultipleChoiceQuestion
    S-->>C: Exam object
    C->>C: Lưu vào Main.test
    C->>T: Mở FormTest
    
    loop Cho mỗi câu hỏi (1-10)
        T->>T: Hiển thị câu hỏi + 4 đáp án
        T->>T: Timer đếm ngược 30 giây
        alt Người dùng chọn đáp án
            T->>T: Lưu đáp án đã chọn
        else Hết giờ
            T->>T: Tự động chuyển câu tiếp
        end
        T->>T: Chuyển câu tiếp theo
    end
    
    T->>T: Tính điểm (mỗi câu đúng = 10 điểm)
    T->>S: Kết nối Socket
    T->>S: "write" + studentId + datetime + score + level
    S->>DB: INSERT INTO BANGDIEM (MASV, MAMH, NGAYTHI, DIEMTHI, TRINHDO, SOCAUDUNG, TONGCAU)
    DB-->>S: INSERT thành công
    S->>DB: SELECT lịch sử thi mới nhất
    DB-->>S: Danh sách Record
    S-->>T: ArrayList<Record>
    T->>T: Mở FormResult hiển thị kết quả
```

### 2.5. Luồng giáo viên thêm câu hỏi

```mermaid
sequenceDiagram
    participant C as Client<br/>(FormTeacher)
    participant S as Server
    participant DB as SQL Server
    
    C->>C: Nhập: nội dung, A, B, C, D, đáp án đúng, trình độ
    C->>C: Validate dữ liệu không rỗng
    C->>S: Kết nối Socket
    C->>S: "addquestion" + magv + noidung + A + B + C + D + dapan + trinhdo
    S->>S: Escape ký tự đặc biệt (SQL injection prevention)
    S->>DB: INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO)
    alt INSERT thành công
        DB-->>S: result > 0
        S-->>C: "SUCCESS"
        C->>C: Hiển thị "Thêm câu hỏi thành công"
        C->>C: Xóa form
    else INSERT thất bại
        DB-->>S: result <= 0
        S-->>C: "FAILED"
        C->>C: Hiển thị "Thêm câu hỏi thất bại"
    end
```

### 2.6. Luồng xem bảng xếp hạng

```mermaid
sequenceDiagram
    participant C as Client<br/>(FormStats)
    participant S as Server
    participant DB as SQL Server
    
    C->>C: Mở FormStats
    loop Cho mỗi trình độ (A, B, C)
        C->>S: Kết nối Socket
        C->>S: "getstats" + trinhdo
        S->>DB: SELECT TOP 3 sv.HO + ' ' + sv.TEN, MAX(bd.DIEMTHI) AS DIEMMAX<br/>FROM BANGDIEM bd JOIN SINHVIEN sv<br/>WHERE bd.TRINHDO = ?<br/>GROUP BY sv.MASV, sv.HO, sv.TEN<br/>ORDER BY DIEMMAX DESC
        DB-->>S: Top 3 sinh viên
        S->>S: Format: "1. Họ tên - điểm\n2. ..."
        S-->>C: String kết quả
        C->>C: Hiển thị trong TextArea tương ứng
    end
```

### 2.7. Luồng xem lịch sử thi

```mermaid
sequenceDiagram
    participant C as Client<br/>(FormBeginTest)
    participant S as Server
    participant DB as SQL Server
    participant R as FormRecord
    
    C->>S: Kết nối Socket
    C->>S: "examhistories" + studentId
    S->>DB: SELECT bd.*, mh.TENMH<br/>FROM BANGDIEM bd JOIN MONHOC mh<br/>WHERE bd.MASV = ?<br/>ORDER BY bd.NGAYTHI DESC
    DB-->>S: Danh sách lịch sử thi
    S->>S: Tạo ArrayList<Record> với subjectName
    S-->>C: ArrayList<Record>
    C->>C: Lưu vào Main.student.setRecords()
    C->>R: Mở FormRecord
    R->>R: Hiển thị dữ liệu trong bảng
```

## 3. Activity Diagram (Sơ đồ hoạt động)

### 3.1. Tổng quan hệ thống

```mermaid
flowchart TD
    Start([Khởi động ứng dụng]) --> FormSignIn[FormSignIn]
    FormSignIn --> Connect{Test kết nối Server}
    Connect -->|Thành công| EnableLogin[Enable nút Đăng nhập/Đăng ký]
    Connect -->|Thất bại| ShowError[Hiển thị lỗi]
    ShowError --> FormSignIn
    
    EnableLogin --> Choice{Chọn hành động}
    Choice -->|Đăng nhập| SignIn[Đăng nhập]
    Choice -->|Đăng ký| Register[Đăng ký]
    
    SignIn --> CheckUser{Kiểm tra User}
    CheckUser -->|Sinh viên| FormBeginTest[FormBeginTest]
    CheckUser -->|Giáo viên| FormTeacher[FormTeacher]
    CheckUser -->|Sai thông tin| ShowError
    
    Register --> ValidateReg{Validate dữ liệu}
    ValidateReg -->|Hợp lệ| SendReg[Gửi dữ liệu đăng ký]
    ValidateReg -->|Không hợp lệ| ShowError
    SendReg --> CheckExists{Username tồn tại?}
    CheckExists -->|Có| ShowError
    CheckExists -->|Không| InsertDB[INSERT vào DB]
    InsertDB -->|Thành công| ShowSuccess[Thông báo thành công]
    ShowSuccess --> FormSignIn
    
    FormBeginTest --> StudentChoice{Chọn chức năng}
    StudentChoice -->|Bắt đầu thi| GetTest[Lấy đề thi]
    StudentChoice -->|Lịch sử thi| GetHistory[Lấy lịch sử]
    StudentChoice -->|Bảng xếp hạng| FormStats[FormStats]
    StudentChoice -->|Đăng xuất| FormSignIn
    
    GetTest --> FormTest[FormTest - Làm bài]
    FormTest --> Submit[Submit bài thi]
    Submit --> WriteResult[Ghi kết quả vào DB]
    WriteResult --> FormResult[FormResult]
    FormResult --> FormBeginTest
    
    GetHistory --> FormRecord[FormRecord]
    FormRecord --> FormBeginTest
    
    FormTeacher --> TeacherChoice{Chọn chức năng}
    TeacherChoice -->|Thêm câu hỏi| AddQuestion[Thêm câu hỏi]
    TeacherChoice -->|Xem thống kê| FormStats
    TeacherChoice -->|Đăng xuất| FormSignIn
    
    AddQuestion --> ValidateQ{Validate câu hỏi}
    ValidateQ -->|Hợp lệ| InsertQ[INSERT vào BODE]
    ValidateQ -->|Không hợp lệ| ShowError
    InsertQ -->|Thành công| ShowSuccess
    ShowSuccess --> FormTeacher
    
    FormStats --> LoadTop3[Load Top 3 cho 3 trình độ]
    LoadTop3 --> DisplayStats[Hiển thị kết quả]
    DisplayStats --> Back{Quay lại}
    Back -->|Từ giáo viên| FormTeacher
    Back -->|Từ sinh viên| FormBeginTest
    
    End([Kết thúc])
```

### 3.2. Luồng làm bài thi chi tiết

```mermaid
flowchart TD
    Start([Bắt đầu thi]) --> Init[Khởi tạo FormTest]
    Init --> LoadQ[Load câu hỏi 1/10]
    LoadQ --> ShowQ[Hiển thị câu hỏi + 4 đáp án]
    ShowQ --> StartTimer[Start timer 30 giây]
    StartTimer --> Wait{Chờ người dùng}
    
    Wait -->|Chọn đáp án| SaveAnswer[Lưu đáp án]
    Wait -->|Hết giờ| AutoNext[Tự động chuyển câu]
    Wait -->|Nộp bài sớm| Submit
    
    SaveAnswer --> CheckLast{Phải câu cuối?}
    AutoNext --> CheckLast
    
    CheckLast -->|Chưa| NextQ[Câu hỏi tiếp theo]
    NextQ --> LoadQ
    
    CheckLast -->|Rồi| Submit[Nộp bài]
    Submit --> Calculate[Tính điểm]
    Calculate --> SendResult[Gửi kết quả lên Server]
    SendResult --> SaveDB[Lưu vào BANGDIEM]
    SaveDB --> ShowResult[Hiển thị kết quả]
    ShowResult --> End([Kết thúc])
```

## 4. Class Diagram (Sơ đồ lớp)

```mermaid
classDiagram
    class Main {
        +Student student
        +Exam test
        +String serverIP
        +int serverPort
        +String sqlUser
        +String sqlPass
        +main(String[] args)
    }
    
    class Student {
        -String studentId
        -String studentName
        -LocalDateTime dateOfBirth
        -String address
        -ArrayList~Record~ records
        +getStudentId()
        +setStudentId()
        +getStudentName()
        +setStudentName()
        +getRecords()
        +setRecords()
    }
    
    class Exam {
        -String level
        -LocalDateTime datetime
        -int score
        -ArrayList~MultipleChoiceQuestion~ multipleChoiceQuestion
        +getLevel()
        +setLevel()
        +getScore()
        +setScore()
    }
    
    class MultipleChoiceQuestion {
        -String question
        -HashMap~String,String~ choices
        -String answer
        +getQuestion()
        +getChoices()
        +getAnswer()
    }
    
    class Record {
        -LocalDate date
        -LocalTime time
        -int score
        -String level
        -String subjectName
        +getDate()
        +getScore()
        +getSubjectName()
    }
    
    class Server {
        +main(String[] args)
        -handleRequest(Socket client)
    }
    
    class DBAccess {
        -Connection con
        -Statement stmt
        +Update(String sql)
        +Query(String sql)
    }
    
    class MyConnection {
        +String sqlUser
        +String sqlPass
        +getConnection() Connection
    }
    
    class FormSignIn {
        -Socket client
        -DataInputStream dataInputStream
        -DataOutputStream dataOutputStream
        -ObjectInputStream objectInputStream
        +btnConnectActionPerformed()
        +btnSignInActionPerformed()
        +btnRegisterActionPerformed()
    }
    
    class FormRegister {
        -Socket client
        -DataOutputStream dataOutputStream
        -ObjectInputStream objectInputStream
        +btnRegisterActionPerformed()
    }
    
    class FormBeginTest {
        -Socket client
        -DataOutputStream dataOutputStream
        -ObjectInputStream objectInputStream
        +startExam(String level)
        +showHistory()
    }
    
    class FormTest {
        -Socket client
        -int score
        -int number
        -int second
        -Timer timer
        +nextQuestion()
        +writeResult()
    }
    
    class FormTeacher {
        -Socket client
        -DataOutputStream dataOutputStream
        -ObjectInputStream objectInputStream
        +addQuestion()
    }
    
    class FormStats {
        -Socket client
        -boolean isFromTeacher
        +loadTop3()
        +loadTop3ForLevel(String level)
    }
    
    class FormRecord {
        -JTable table
        +loadData()
    }
    
    Main --> Student
    Main --> Exam
    Student --> Record
    Exam --> MultipleChoiceQuestion
    FormSignIn --> Main
    FormRegister --> Main
    FormBeginTest --> Main
    FormTest --> Main
    FormTeacher --> Main
    FormStats --> Main
    FormRecord --> Main
    
    Server --> DBAccess
    DBAccess --> MyConnection
    Server --> Student
    Server --> Exam
    Server --> Record
```

## 5. Component Diagram (Sơ đồ thành phần)

```mermaid
graph TB
    subgraph "Client Application"
        UI[GUI Forms<br/>FormSignIn, FormRegister,<br/>FormBeginTest, FormTest,<br/>FormTeacher, FormStats,<br/>FormRecord]
        Models[Models<br/>Student, Exam,<br/>Record, MultipleChoiceQuestion]
        NetworkC[Network Client<br/>Socket, DataStream,<br/>ObjectStream]
    end
    
    subgraph "Server Application"
        Server[Server<br/>Request Handler]
        DBAccess[DBAccess<br/>SQL Operations]
        MyConn[MyConnection<br/>SQL Connection]
    end
    
    subgraph "Database"
        SQLServer[(SQL Server<br/>KIEMTRALTM)]
        Tables[SINHVIEN<br/>GIAOVIEN<br/>MONHOC<br/>BODE<br/>BANGDIEM]
    end
    
    UI --> Models
    UI --> NetworkC
    NetworkC <-->|Socket Port 1234| Server
    Server --> DBAccess
    DBAccess --> MyConn
    MyConn -->|JDBC| SQLServer
    SQLServer --> Tables
```

## 6. Deployment Diagram (Sơ đồ triển khai)

```mermaid
graph TB
    subgraph "Máy A (Server + Client)"
        ServerApp[Server Application<br/>Port 1234]
        ClientAppA[Client Application]
        SQLServerA[(SQL Server<br/>localhost:1433)]
    end
    
    subgraph "Máy B (Client only)"
        ClientAppB[Client Application]
    end
    
    subgraph "Network"
        LAN[LAN Network]
    end
    
    ServerApp --> SQLServerA
    ClientAppA <-->|localhost| ServerApp
    ClientAppB <-->|IP Máy A| ServerApp
    ServerApp <--> LAN
    ClientAppB <--> LAN
```

## 7. Database Schema (Sơ đồ cơ sở dữ liệu)

```mermaid
erDiagram
    SINHVIEN {
        string MASV PK
        string HO
        string TEN
        date NGAYSINH
        string DIACHI
        string SODIENTHOAI
        string EMAIL
        string MAKHOA
        string Username
        string Password
    }
    
    GIAOVIEN {
        string MAGV PK
        string HOGV
        string TENGV
        string MAKHOA
        string Username
        string Password
    }
    
    MONHOC {
        string MAMH PK
        string TENMH
        string MAKHOA
    }
    
    BODE {
        int CAUHOI PK
        string MAMH FK
        string MAGV FK
        string NOIDUNG
        string A
        string B
        string C
        string D
        string DAP_AN
        string TRINHDO
    }
    
    BANGDIEM {
        int ID PK
        string MASV FK
        string MAMH FK
        datetime NGAYTHI
        int DIEMTHI
        string TRINHDO
        int SOCAUDUNG
        int TONGCAU
    }
    
    SINHVIEN ||--o{ BANGDIEM : "có"
    GIAOVIEN ||--o{ BODE : "tạo"
    MONHOC ||--o{ BODE : "thuộc"
    MONHOC ||--o{ BANGDIEM : "thi"
```

## 8. Ghi chú

### Các lệnh giao tiếp Client-Server:
1. **"testconnection"** - Test kết nối SQL Server
2. **"signin"** - Đăng nhập
3. **"register"** - Đăng ký tài khoản
4. **"gettest"** - Lấy đề thi
5. **"write"** - Ghi kết quả thi
6. **"examhistories"** - Lấy lịch sử thi
7. **"addquestion"** - Thêm câu hỏi (giáo viên)
8. **"getstats"** - Lấy bảng xếp hạng Top 3

### Port và Protocol:
- **Server Port**: 1234
- **SQL Server Port**: 1433
- **Protocol**: TCP/IP Socket
- **Data Format**: UTF-8 String, Java Object Serialization

### Các trình độ thi:
- **A**: Cơ bản
- **B**: Trung bình
- **C**: Nâng cao

### Cấu trúc đề thi:
- 10 câu hỏi ngẫu nhiên
- Mỗi câu 10 điểm
- Tổng điểm: 100 điểm
- Thời gian: 30 giây/câu

