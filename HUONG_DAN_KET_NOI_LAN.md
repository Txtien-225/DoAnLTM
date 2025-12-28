# Hướng dẫn kết nối qua mạng LAN

## Tình huống
- **Máy A**: Có SQL Server, chạy Server + Client
- **Máy B**: Chỉ chạy Client, muốn kết nối đến Server trên máy A

## Các bước cấu hình

### 1. Trên máy A (Máy chạy Server)

#### a) Kiểm tra IP của máy A
- Mở Command Prompt (cmd)
- Gõ: `ipconfig`
- Tìm dòng **IPv4 Address** (VD: `192.168.1.100`)

#### b) Mở Firewall cho port 1234
**Windows Firewall:**
1. Mở **Windows Defender Firewall** → **Advanced settings**
2. Chọn **Inbound Rules** → **New Rule**
3. Chọn **Port** → Next
4. Chọn **TCP**, nhập port **1234** → Next
5. Chọn **Allow the connection** → Next
6. Chọn tất cả (Domain, Private, Public) → Next
7. Đặt tên: "MultipleChoiceTest Server" → Finish

**Hoặc dùng PowerShell (Run as Administrator):**
```powershell
New-NetFirewallRule -DisplayName "MultipleChoiceTest Server" -Direction Inbound -LocalPort 1234 -Protocol TCP -Action Allow
```

#### c) Cấu hình SQL Server cho phép Remote Connection
1. Mở **SQL Server Configuration Manager**
2. **SQL Server Network Configuration** → **Protocols for MSSQLSERVER**
3. Bật **TCP/IP** (nếu chưa bật)
4. Click phải **TCP/IP** → **Properties** → Tab **IP Addresses**
5. Scroll xuống **IPAll**, đảm bảo:
   - **TCP Dynamic Ports**: (để trống hoặc có giá trị)
   - **TCP Port**: `1433` (hoặc port SQL Server của bạn)
6. **OK** → Restart **SQL Server Service**

#### d) Kiểm tra SQL Server Authentication
- Đảm bảo SQL Server cho phép **SQL Server Authentication** (không chỉ Windows Authentication)
- Mở **SQL Server Management Studio** → Right-click Server → **Properties** → **Security**
- Chọn **SQL Server and Windows Authentication mode**

### 2. Trên máy B (Máy chạy Client)

#### a) Mở ứng dụng Client
- Chạy `Main.java` hoặc file JAR

#### b) Nhập thông tin kết nối
- **Server IP**: Nhập IP của máy A (VD: `192.168.1.100`)
- **SQL User**: Nhập username SQL Server (VD: `sa`)
- **SQL Pass**: Nhập password SQL Server
- Click **Kết nối**

### 3. Kiểm tra kết nối

#### Test từ máy B đến máy A:
Mở Command Prompt trên máy B:
```cmd
telnet [IP_MÁY_A] 1234
```
Nếu kết nối được → Firewall OK

#### Test SQL Server từ máy B:
Mở Command Prompt trên máy B:
```cmd
sqlcmd -S [IP_MÁY_A] -U sa -P [password]
```
Nếu kết nối được → SQL Server OK

## Lưu ý quan trọng

1. **Cùng mạng LAN**: Cả 2 máy phải cùng mạng (cùng router/switch)
2. **IP tĩnh**: Nên đặt IP tĩnh cho máy A để không bị đổi IP
3. **Antivirus**: Có thể chặn kết nối, cần thêm exception
4. **SQL Server Port**: Mặc định là 1433, nếu đổi thì cần cấu hình trong `MyConnection.java`

## Xử lý lỗi

### Lỗi: "Không thể kết nối đến Server"
- Kiểm tra Server đã chạy chưa
- Kiểm tra Firewall đã mở port 1234 chưa
- Kiểm tra IP có đúng không: `ping [IP_MÁY_A]`

### Lỗi: "Sai username/password SQL Server"
- Kiểm tra SQL Server đã cho phép Remote Connection chưa
- Kiểm tra username/password có đúng không
- Test kết nối SQL từ máy B bằng `sqlcmd`

### Lỗi: "Connection timeout"
- Kiểm tra Firewall
- Kiểm tra Antivirus
- Kiểm tra SQL Server đã bật TCP/IP chưa

