package Server;

import Models.MultipleChoiceQuestion;
import Models.Student;
import Models.Exam;
import Models.Record;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.*;
import java.util.ArrayList;

public class Server {

    public static void main(String[] args) throws IOException, SQLException, ClassNotFoundException {
        int port = 1234;
        // TCP Server: Tạo ServerSocket để lắng nghe kết nối từ client
        ServerSocket server = new ServerSocket(port);
        System.out.println("Server is running at port " + port);

        while (true) {
            // TCP Server: Chấp nhận kết nối từ client (blocking call)
            Socket client = server.accept();
            System.out.println(client.getInetAddress().getCanonicalHostName() + " connected to Server");
            // TCP Server: Tạo DataInputStream để nhận dữ liệu từ client
            DataInputStream dataInputStream = new DataInputStream(client.getInputStream());
            // TCP Server: Tạo ObjectOutputStream để gửi đối tượng cho client
            ObjectOutputStream objectOutputStream = new ObjectOutputStream(client.getOutputStream());
            // TCP Server: Đọc chuỗi option từ client
            String option = dataInputStream.readUTF();
            System.out.println(option);
            switch (option) {
                case "testconnection": {
                    // TCP Server: Đọc username và password SQL từ client
                    String sqlUser = dataInputStream.readUTF();
                    String sqlPass = dataInputStream.readUTF();
                    System.out.println("Test connection with SQL: " + sqlUser);
                    
                    try {
                        // Test SQL connection
                        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                        String URL = "jdbc:sqlserver://localhost:1433;databaseName=KIEMTRALTM;user=" + sqlUser + ";password=" + sqlPass + ";encrypt=false;trustServerCertificate=true";
                        java.sql.Connection testCon = java.sql.DriverManager.getConnection(URL);
                        testCon.close();
                        
                        // Lưu credentials để các request sau dùng
                        MyConnection.sqlUser = sqlUser;
                        MyConnection.sqlPass = sqlPass;
                        
                        // TCP Server: Gửi kết quả SUCCESS về client
                        objectOutputStream.writeObject("SUCCESS");
                        System.out.println("SQL connection test: SUCCESS");
                    } catch (Exception ex) {
                        // TCP Server: Gửi kết quả FAILED về client
                        objectOutputStream.writeObject("FAILED");
                        System.out.println("SQL connection test: FAILED - " + ex.getMessage());
                    }
                    break;
                }
                
                case "signin": {
                    System.out.println("Sign In");
                    // TCP Server: Đọc username và password từ client
                    String username = dataInputStream.readUTF();
                    String password = dataInputStream.readUTF();

                    System.out.println(username + " " + password);
                    Student student = new Student();
                    try {
                        DBAccess db = new DBAccess();
                        // Thử đăng nhập sinh viên trước
                        String GET_STUDENT = "SELECT * FROM SINHVIEN WHERE Username = '" + username + "' AND Password = '" + password + "'";
                        System.out.println(GET_STUDENT);
                        ResultSet rs = db.Query(GET_STUDENT);
                        String studentId = "";
                        
                        if (rs.next()) {
                            studentId = rs.getString("MASV").trim();
                            student = new Student();
                            student.setStudentId(rs.getString("MASV").trim());
                            student.setStudentName(rs.getString("HO").trim() + " " + rs.getString("TEN").trim());
                            student.setDateOfBirth(rs.getTimestamp("NGAYSINH").toLocalDateTime());
                            student.setAddress(rs.getString("DIACHI").trim());
                        } else {
                            // Nếu không phải sinh viên, thử đăng nhập giáo viên
                            String GET_TEACHER = "SELECT * FROM GIAOVIEN WHERE Username = '" + username + "' AND Password = '" + password + "'";
                            System.out.println(GET_TEACHER);
                            ResultSet rsGV = db.Query(GET_TEACHER);
                            
                            if (rsGV.next()) {
                                studentId = rsGV.getString("MAGV").trim();
                                student = new Student();
                                student.setStudentId(rsGV.getString("MAGV").trim());
                                student.setStudentName(rsGV.getString("HOGV").trim() + " " + rsGV.getString("TENGV").trim());
                                // Giáo viên không có ngày sinh trong DB, set null
                                student.setDateOfBirth(java.time.LocalDateTime.now());
                                student.setAddress("Giáo viên");
                            }
                        }

                        String GET_RECORD = "SELECT bd.*, mh.TENMH FROM BANGDIEM bd JOIN MONHOC mh ON bd.MAMH = mh.MAMH WHERE bd.MASV = '" + studentId + "' ORDER BY bd.NGAYTHI DESC";
                        ResultSet rs1 = db.Query(GET_RECORD);
                        System.out.println(GET_RECORD);

                        while (rs1.next()) {
                            Record record = new Record();
                            record.setDate(rs1.getTimestamp("NGAYTHI").toLocalDateTime().toLocalDate());
                            record.setTime(rs1.getTimestamp("NGAYTHI").toLocalDateTime().toLocalTime());
                            record.setScore(rs1.getInt("DIEMTHI"));
                            record.setLevel(rs1.getString("TRINHDO"));
                            // Lấy tên môn học từ cột TENMH
                            record.setSubjectName(rs1.getString("TENMH").trim());

                            student.getRecords().add(record);
                        }

                        // TCP Server: Gửi đối tượng student về client
                        objectOutputStream.writeObject(student);
                        System.out.println("student object sent");

                    } catch (SQLException ex) {
                        System.err.println(ex.getMessage());
                    }

                    break;
                }

                case "register": {
                    System.out.println("=== REGISTER REQUEST ===");
                    // TCP Server: Đọc dữ liệu đăng ký từ client (thứ tự: ho, ten, dobStr, diachi, phone, email, maKhoa, username, password)
                    String ho = dataInputStream.readUTF();
                    System.out.println("[1] ho = " + ho);
                    String ten = dataInputStream.readUTF();
                    System.out.println("[2] ten = " + ten);
                    String dobStr = dataInputStream.readUTF(); // yyyy-MM-dd hoặc rỗng
                    System.out.println("[3] dobStr = " + dobStr);
                    String diachi = dataInputStream.readUTF();
                    System.out.println("[4] diachi = " + diachi);
                    String phone = dataInputStream.readUTF();
                    System.out.println("[5] phone = " + phone);
                    String email = dataInputStream.readUTF();
                    System.out.println("[6] email = " + email);
                    String maKhoa = dataInputStream.readUTF();
                    System.out.println("[7] maKhoa = " + maKhoa);
                    String username = dataInputStream.readUTF();
                    System.out.println("[8] username = " + username);
                    String password = dataInputStream.readUTF();
                    System.out.println("[9] password = " + password);
                    
                    // Debug log tổng hợp
                    System.out.println("=== REGISTER DATA ===");
                    System.out.println("ho=" + ho + ", ten=" + ten);
                    System.out.println("phone=" + phone + ", email=" + email + ", maKhoa=" + maKhoa);
                    System.out.println("username=" + username + ", password=" + password);
                    System.out.println("====================");

                    try {
                        DBAccess db = new DBAccess();

                        // Kiểm tra trùng username ở cả bảng SINHVIEN và GIAOVIEN
                        String CHECK_USER = "SELECT 1 FROM SINHVIEN WHERE Username = '" + username + "' "
                                + "UNION SELECT 1 FROM GIAOVIEN WHERE Username = '" + username + "'";
                        ResultSet rsCheck = db.Query(CHECK_USER);
                        if (rsCheck != null && rsCheck.next()) {
                            // TCP Server: Gửi thông báo username đã tồn tại về client
                            objectOutputStream.writeObject("EXISTS");
                            System.out.println("Register failed: username existed");
                            break;
                        }

                        // Sinh mã sinh viên mới dạng SVxxx
                        String GET_MAX_MASV = "SELECT TOP 1 MASV FROM SINHVIEN WHERE MASV LIKE 'SV%' ORDER BY MASV DESC";
                        ResultSet rsMax = db.Query(GET_MAX_MASV);
                        String newId = "SV001";
                        if (rsMax != null && rsMax.next()) {
                            String lastId = rsMax.getString("MASV").trim(); // ví dụ: SV005
                            String numberPart = lastId.replaceAll("\\D", "");
                            try {
                                int num = Integer.parseInt(numberPart);
                                num++;
                                newId = String.format("SV%03d", num);
                            } catch (NumberFormatException ex) {
                                // giữ mặc định SV001 nếu parse lỗi
                            }
                        }

                        // Chuẩn bị giá trị ngày sinh
                        String ngaySinhValue;
                        if (dobStr == null || dobStr.trim().isEmpty()) {
                            ngaySinhValue = "NULL";
                        } else {
                            // dobStr đã là yyyy-MM-dd từ client
                            ngaySinhValue = "'" + dobStr + "'";
                        }

                        String hoEsc = ho.replace("'", "''");
                        String tenEsc = ten.replace("'", "''");
                        String diachiEsc = diachi.replace("'", "''");
                        
                        // Xử lý các trường có thể NULL - kiểm tra kỹ
                        String phoneValue;
                        if (phone == null || phone.trim().isEmpty()) {
                            phoneValue = "NULL";
                        } else {
                            String phoneEsc = phone.replace("'", "''");
                            phoneValue = "N'" + phoneEsc + "'";
                        }
                        
                        String emailValue;
                        if (email == null || email.trim().isEmpty()) {
                            emailValue = "NULL";
                        } else {
                            String emailEsc = email.replace("'", "''");
                            emailValue = "N'" + emailEsc + "'";
                        }
                        
                        String maKhoaValue;
                        if (maKhoa == null || maKhoa.trim().isEmpty()) {
                            maKhoaValue = "NULL";
                        } else {
                            maKhoaValue = "'" + maKhoa + "'";
                        }

                        // Escape username và password
                        String usernameEsc = username.replace("'", "''");
                        String passwordEsc = password.replace("'", "''");
                        
                        // INSERT với đúng thứ tự: MASV, HO, TEN, NGAYSINH, DIACHI, SODIENTHOAI, EMAIL, MAKHOA, Username, Password
                        String INSERT_STUDENT = "INSERT INTO SINHVIEN(MASV, HO, TEN, NGAYSINH, DIACHI, SODIENTHOAI, EMAIL, MAKHOA, Username, Password) VALUES("
                                + "'" + newId + "', N'" + hoEsc + "', N'" + tenEsc + "', "
                                + ngaySinhValue + ", N'" + diachiEsc + "', " + phoneValue + ", " + emailValue + ", " + maKhoaValue + ", '"
                                + usernameEsc + "', '" + passwordEsc + "')";
                        System.out.println("=== INSERT SQL ===");
                        System.out.println(INSERT_STUDENT);
                        System.out.println("=== VALUES VERIFICATION ===");
                        System.out.println("phone=" + phone + " -> SODIENTHOAI");
                        System.out.println("email=" + email + " -> EMAIL");
                        System.out.println("maKhoa=" + maKhoa + " -> MAKHOA");
                        System.out.println("username=" + username + " -> Username");
                        System.out.println("password=" + password + " -> Password");
                        System.out.println("==================");
                        int result = db.Update(INSERT_STUDENT);

                        if (result > 0) {
                            // TCP Server: Gửi kết quả đăng ký thành công về client
                            objectOutputStream.writeObject("SUCCESS");
                            System.out.println("Register success, MASV=" + newId);
                        } else {
                            // TCP Server: Gửi kết quả đăng ký thất bại về client
                            objectOutputStream.writeObject("FAILED");
                            System.out.println("Register failed: DB error");
                        }
                    } catch (Exception ex) {
                        try {
                            // TCP Server: Gửi kết quả FAILED về client khi có lỗi
                            objectOutputStream.writeObject("FAILED");
                        } catch (IOException e) {
                            System.err.println(e.getMessage());
                        }
                        System.err.println(ex.getMessage());
                    }

                    break;
                }

                case "write": {
                    // TCP Server: Đọc dữ liệu kết quả thi từ client (studentId, datetime, score, level)
                    String studentId = dataInputStream.readUTF();
                    String datetime = dataInputStream.readUTF();
                    String score = dataInputStream.readUTF();
                    String level = dataInputStream.readUTF();

                    DBAccess db = new DBAccess();
                    // Thêm MAMH (mặc định JAVA) và tính số câu đúng
                    int diem = Integer.parseInt(score);
                    int soCauDung = diem / 10; // Mỗi câu 10 điểm (10 câu = 100 điểm)
                    String WRITE_RESULT = "INSERT INTO BANGDIEM(MASV, MAMH, NGAYTHI, DIEMTHI, TRINHDO, SOCAUDUNG, TONGCAU) VALUES('" + studentId + "', 'JAVA', '" + datetime + "', '" + score + "', '" + level + "', " + soCauDung + ", 10)";
                    System.out.println(WRITE_RESULT);
                    db.Update(WRITE_RESULT);
                    System.out.println("WRITE SUCCESSFULLY");

                    ArrayList<Record> records = new ArrayList<>();
                    try {
                        String GET_RECORD = "SELECT bd.*, mh.TENMH FROM BANGDIEM bd JOIN MONHOC mh ON bd.MAMH = mh.MAMH WHERE bd.MASV = '" + studentId + "' ORDER BY bd.NGAYTHI DESC";
                        System.out.println(GET_RECORD);
                        ResultSet rs = db.Query(GET_RECORD);

                        while (rs.next()) {
                            Record record = new Record();
                            record.setDate(rs.getTimestamp("NGAYTHI").toLocalDateTime().toLocalDate());
                            record.setTime(rs.getTimestamp("NGAYTHI").toLocalDateTime().toLocalTime());
                            record.setScore(rs.getInt("DIEMTHI"));
                            record.setLevel(rs.getString("TRINHDO"));
                            // Lấy tên môn học
                            record.setSubjectName(rs.getString("TENMH").trim());

                            records.add(record);
                        }

                        // TCP Server: Gửi danh sách records về client
                        objectOutputStream.writeObject(records);
                        System.out.println("records sent");

                    } catch (SQLException ex) {
                        System.err.println(ex.getMessage());
                    }
                    break;
                }

                case "examhistories": {
                    // TCP Server: Đọc studentId từ client để lấy lịch sử thi
                    String studentId = dataInputStream.readUTF();
                    ArrayList<Record> records = new ArrayList<>();

                    try {
                        DBAccess db = new DBAccess();
                        // Lấy lịch sử thi kèm tên môn học
                        String GET_RECORD = "SELECT bd.*, mh.TENMH FROM BANGDIEM bd JOIN MONHOC mh ON bd.MAMH = mh.MAMH WHERE bd.MASV = '" + studentId + "' ORDER BY bd.NGAYTHI DESC";
                        System.out.println(GET_RECORD);
                        ResultSet rs = db.Query(GET_RECORD);

                        while (rs.next()) {
                            Record record = new Record();
                            record.setDate(rs.getTimestamp("NGAYTHI").toLocalDateTime().toLocalDate());
                            record.setTime(rs.getTimestamp("NGAYTHI").toLocalDateTime().toLocalTime());
                            record.setScore(rs.getInt("DIEMTHI"));
                            record.setLevel(rs.getString("TRINHDO"));
                            // Lấy tên môn học
                            record.setSubjectName(rs.getString("TENMH").trim());

                            records.add(record);
                        }

                        // TCP Server: Gửi danh sách lịch sử thi về client
                        objectOutputStream.writeObject(records);
                        System.out.println("exam histories sent");

                    } catch (SQLException ex) {
                        System.err.println(ex.getMessage());
                    }

                    break;
                }

                case "gettest": {
                    // TCP Server: Đọc trình độ (level) từ client để lấy đề thi
                    String level = dataInputStream.readUTF();

                    Exam test = new Exam();
                    test.setLevel(level);

                    try {
                        DBAccess db = new DBAccess();
                        // Lấy 10 câu hỏi ngẫu nhiên (mỗi câu 10 điểm)
                        String GET_RANDOM_QUESTION = "SELECT TOP 10 * FROM BODE WHERE TRINHDO = '" + test.getLevel() + "' AND MAMH = 'JAVA' ORDER BY NEWID()";
                        System.out.println(GET_RANDOM_QUESTION);
                        ResultSet rs = db.Query(GET_RANDOM_QUESTION);

                        while (rs.next()) {
                            MultipleChoiceQuestion multipleChoiceQuestion = new MultipleChoiceQuestion();
                            multipleChoiceQuestion.setQuestion(rs.getString("NOIDUNG").trim());
                            multipleChoiceQuestion.setAnswer(rs.getString("DAP_AN").trim());

                            multipleChoiceQuestion.getChoices().put("A", rs.getString("A").trim());
                            multipleChoiceQuestion.getChoices().put("B", rs.getString("B").trim());
                            multipleChoiceQuestion.getChoices().put("C", rs.getString("C").trim());
                            multipleChoiceQuestion.getChoices().put("D", rs.getString("D").trim());

                            ArrayList<MultipleChoiceQuestion> list = test.getMultipleChoiceQuestion();
                            list.add(multipleChoiceQuestion);
                            test.setMultipleChoiceQuestion(list);
                        }

                        // TCP Server: Gửi đề thi (Exam object) về client
                        objectOutputStream.writeObject(test);
                        System.out.println("multipleChoiceQuestion sent");

                    } catch (SQLException ex) {
                        System.err.println(ex.getMessage());
                    }

                    break;
                }
                case "addquestion": {
                    // TCP Server: Đọc dữ liệu câu hỏi từ client (magv, noidung, answerA-D, dapan, trinhdo)
                    String magv = dataInputStream.readUTF();
                    String noidung = dataInputStream.readUTF();
                    String answerA = dataInputStream.readUTF();
                    String answerB = dataInputStream.readUTF();
                    String answerC = dataInputStream.readUTF();
                    String answerD = dataInputStream.readUTF();
                    String dapan = dataInputStream.readUTF();
                    String trinhdo = dataInputStream.readUTF();

                    try {
                        DBAccess db = new DBAccess();
                        String INSERT_QUESTION = "INSERT INTO BODE (MAMH, MAGV, NOIDUNG, A, B, C, D, DAP_AN, TRINHDO) VALUES ('JAVA', '" 
                            + magv + "', N'" + noidung.replace("'", "''") + "', N'" 
                            + answerA.replace("'", "''") + "', N'" 
                            + answerB.replace("'", "''") + "', N'" 
                            + answerC.replace("'", "''") + "', N'" 
                            + answerD.replace("'", "''") + "', '" 
                            + dapan + "', '" + trinhdo + "')";
                        System.out.println(INSERT_QUESTION);
                        int result = db.Update(INSERT_QUESTION);
                        
                        if (result > 0) {
                            // TCP Server: Gửi kết quả thêm câu hỏi thành công về client
                            objectOutputStream.writeObject("SUCCESS");
                            System.out.println("Question added successfully");
                        } else {
                            // TCP Server: Gửi kết quả thêm câu hỏi thất bại về client
                            objectOutputStream.writeObject("FAILED");
                            System.out.println("Failed to add question");
                        }
                    } catch (Exception ex) {
                        try {
                            // TCP Server: Gửi kết quả FAILED về client khi có lỗi
                            objectOutputStream.writeObject("FAILED");
                        } catch (IOException e) {
                            System.err.println(e.getMessage());
                        }
                        System.err.println(ex.getMessage());
                    }
                    break;
                }

                case "getstats": {
                    // TCP Server: Đọc trình độ từ client để lấy thống kê
                    String trinhdo = dataInputStream.readUTF();

                    try {
                        DBAccess db = new DBAccess();
                        // Lấy TOP 3 người có điểm cao nhất theo trình độ
                        String GET_TOP3 = "SELECT TOP 3 sv.HO + ' ' + sv.TEN AS HOTEN, MAX(bd.DIEMTHI) AS DIEMMAX " +
                            "FROM BANGDIEM bd JOIN SINHVIEN sv ON bd.MASV = sv.MASV " +
                            "WHERE bd.TRINHDO = '" + trinhdo + "' " +
                            "GROUP BY sv.MASV, sv.HO, sv.TEN " +
                            "ORDER BY DIEMMAX DESC";
                        System.out.println(GET_TOP3);
                        ResultSet rs = db.Query(GET_TOP3);
                        
                        StringBuilder sb = new StringBuilder();
                        int rank = 1;
                        while (rs.next() && rank <= 3) {
                            String hoTen = rs.getString("HOTEN");
                            int diem = rs.getInt("DIEMMAX");
                            sb.append(rank).append(". ").append(hoTen).append(" - ").append(diem).append(" điểm\n");
                            rank++;
                        }
                        
                        String result = sb.length() > 0 ? sb.toString() : "Chưa có dữ liệu";
                        // TCP Server: Gửi kết quả thống kê Top 3 về client
                        objectOutputStream.writeObject(result);
                        System.out.println("Top 3 sent: " + result);
                    } catch (Exception ex) {
                        try {
                            // TCP Server: Gửi thông báo "Chưa có dữ liệu" về client khi có lỗi
                            objectOutputStream.writeObject("Chưa có dữ liệu");
                        } catch (IOException e) {
                            System.err.println(e.getMessage());
                        }
                        System.err.println(ex.getMessage());
                    }
                    break;
                }

                default: {
                    break;
                }
            }

            // TCP Server: Đóng kết nối với client sau khi xử lý xong request
            client.close();
            System.out.println(client.getInetAddress().getHostName() + " disconnected");
        }
    }
}
