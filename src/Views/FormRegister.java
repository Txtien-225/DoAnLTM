package Views;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;

/**
 * Form đăng ký tài khoản sinh viên mới.
 * Gửi lệnh "register" lên Server để thêm bản ghi vào bảng SINHVIEN.
 */
public class FormRegister extends javax.swing.JFrame {

    Socket client;
    DataOutputStream dataOutputStream;
    ObjectInputStream objectInputStream;
    int port = Main.serverPort;
    String host = Main.serverIP;

    public FormRegister() {
        initComponents();
        this.setLocationRelativeTo(null);
    }

    private void initComponents() {

        jLabelTitle = new javax.swing.JLabel();
        jLabelFullName = new javax.swing.JLabel();
        jLabelDob = new javax.swing.JLabel();
        jLabelAddress = new javax.swing.JLabel();
        jLabelPhone = new javax.swing.JLabel();
        jLabelEmail = new javax.swing.JLabel();
        jLabelMaKhoa = new javax.swing.JLabel();
        jLabelUsername = new javax.swing.JLabel();
        jLabelPassword = new javax.swing.JLabel();
        jLabelPassword2 = new javax.swing.JLabel();
        txtFullName = new javax.swing.JTextField();
        txtDob = new javax.swing.JTextField();
        txtAddress = new javax.swing.JTextField();
        txtPhone = new javax.swing.JTextField();
        txtEmail = new javax.swing.JTextField();
        cboMaKhoa = new javax.swing.JComboBox<>();
        txtUsername = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        txtPassword2 = new javax.swing.JPasswordField();
        btnRegister = new javax.swing.JButton();
        btnCancel = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Đăng ký tài khoản");
        setResizable(false);

        jLabelTitle.setFont(new java.awt.Font("Tahoma", 1, 16)); // NOI18N
        jLabelTitle.setText("Đăng ký tài khoản sinh viên");

        jLabelFullName.setText("Họ và tên:");
        jLabelDob.setText("Ngày sinh (dd/MM/yyyy):");
        jLabelAddress.setText("Địa chỉ:");
        jLabelPhone.setText("Số điện thoại:");
        jLabelEmail.setText("Email:");
        jLabelMaKhoa.setText("Mã khoa:");
        jLabelUsername.setText("Username:");
        jLabelPassword.setText("Password:");
        jLabelPassword2.setText("Nhập lại password:");

        // ComboBox Mã khoa
        cboMaKhoa.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Không chọn", "CNTT", "DIEN", "COKHI", "KTXD" }));

        btnRegister.setText("Đăng ký");
        btnRegister.addActionListener(evt -> btnRegisterActionPerformed(evt));

        btnCancel.setText("Hủy");
        btnCancel.addActionListener(evt -> {
            this.dispose();
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabelTitle)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabelFullName)
                            .addComponent(jLabelDob)
                            .addComponent(jLabelAddress)
                            .addComponent(jLabelPhone)
                            .addComponent(jLabelEmail)
                            .addComponent(jLabelMaKhoa)
                            .addComponent(jLabelUsername)
                            .addComponent(jLabelPassword)
                            .addComponent(jLabelPassword2))
                        .addGap(10, 10, 10)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtFullName)
                            .addComponent(txtDob)
                            .addComponent(txtAddress)
                            .addComponent(txtPhone)
                            .addComponent(txtEmail)
                            .addComponent(cboMaKhoa, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtUsername)
                            .addComponent(txtPassword)
                            .addComponent(txtPassword2, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addComponent(btnCancel, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabelTitle)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelFullName)
                    .addComponent(txtFullName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelDob)
                    .addComponent(txtDob, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelAddress)
                    .addComponent(txtAddress, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelPhone)
                    .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelEmail)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelMaKhoa)
                    .addComponent(cboMaKhoa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelUsername)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelPassword)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabelPassword2)
                    .addComponent(txtPassword2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnRegister)
                    .addComponent(btnCancel))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        pack();
    }

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {
        String fullName = txtFullName.getText().trim();
        String dobInput = txtDob.getText().trim();
        String address = txtAddress.getText().trim();
        String phone = txtPhone.getText().trim();
        String email = txtEmail.getText().trim();
        String maKhoa = (String) cboMaKhoa.getSelectedItem();
        if (maKhoa == null || "Không chọn".equals(maKhoa)) {
            maKhoa = "";
        }
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String password2 = new String(txtPassword2.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Họ tên, Username và Password!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!password.equals(password2)) {
            JOptionPane.showMessageDialog(this, "Mật khẩu nhập lại không khớp!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Tách họ và tên: phần cuối là tên, phần đầu là họ + tên lót
        String ho = fullName;
        String ten = "";
        int idx = fullName.lastIndexOf(" ");
        if (idx > 0) {
            ho = fullName.substring(0, idx).trim();
            ten = fullName.substring(idx + 1).trim();
        }

        // Chuyển ngày sinh sang định dạng yyyy-MM-dd cho server
        String dobStr = "";
        if (!dobInput.isEmpty()) {
            try {
                DateTimeFormatter inFmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                LocalDate d = LocalDate.parse(dobInput, inFmt);
                dobStr = d.format(DateTimeFormatter.ISO_DATE); // yyyy-MM-dd
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Ngày sinh không hợp lệ! Định dạng đúng: dd/MM/yyyy", "Lỗi", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            client = new Socket(host, port);
            dataOutputStream = new DataOutputStream(client.getOutputStream());
            objectInputStream = new ObjectInputStream(client.getInputStream());

            // Debug log trước khi gửi
            System.out.println("=== CLIENT SENDING DATA ===");
            System.out.println("ho=" + ho + ", ten=" + ten);
            System.out.println("dobStr=" + dobStr + ", address=" + address);
            System.out.println("phone=" + phone + ", email=" + email + ", maKhoa=" + maKhoa);
            System.out.println("username=" + username + ", password=" + password);
            System.out.println("===========================");

            dataOutputStream.writeUTF("register");
            dataOutputStream.writeUTF(ho);
            dataOutputStream.writeUTF(ten);
            dataOutputStream.writeUTF(dobStr);
            dataOutputStream.writeUTF(address);
            dataOutputStream.writeUTF(phone);
            dataOutputStream.writeUTF(email);
            dataOutputStream.writeUTF(maKhoa);
            dataOutputStream.writeUTF(username);
            dataOutputStream.writeUTF(password);
            
            // Flush để đảm bảo dữ liệu được gửi ngay
            dataOutputStream.flush();

            String result = (String) objectInputStream.readObject();
            client.close();

            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Đăng ký thành công!\nBạn có thể đăng nhập với tài khoản vừa tạo.", "Thành công", JOptionPane.INFORMATION_MESSAGE);
                this.dispose();
            } else if ("EXISTS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Username đã tồn tại, vui lòng chọn tên khác!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Đăng ký thất bại! Vui lòng thử lại.", "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi kết nối: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Variables
    private javax.swing.JButton btnCancel;
    private javax.swing.JButton btnRegister;
    private javax.swing.JComboBox<String> cboMaKhoa;
    private javax.swing.JLabel jLabelAddress;
    private javax.swing.JLabel jLabelDob;
    private javax.swing.JLabel jLabelEmail;
    private javax.swing.JLabel jLabelFullName;
    private javax.swing.JLabel jLabelMaKhoa;
    private javax.swing.JLabel jLabelPassword;
    private javax.swing.JLabel jLabelPassword2;
    private javax.swing.JLabel jLabelPhone;
    private javax.swing.JLabel jLabelTitle;
    private javax.swing.JLabel jLabelUsername;
    private javax.swing.JTextField txtAddress;
    private javax.swing.JTextField txtDob;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtFullName;
    private javax.swing.JPasswordField txtPassword;
    private javax.swing.JPasswordField txtPassword2;
    private javax.swing.JTextField txtPhone;
    private javax.swing.JTextField txtUsername;
}


