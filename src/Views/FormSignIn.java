/*
 * Form đăng nhập - Hỗ trợ kết nối qua mạng LAN
 */
package Views;

import Models.Student;
import java.awt.Color;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.io.ObjectInputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

public class FormSignIn extends javax.swing.JFrame {

    Socket client;
    DataInputStream dataInputStream;
    DataOutputStream dataOutputStream;
    ObjectInputStream objectInputStream;
    int port = 1234;

    public FormSignIn() {
        initComponents();
        this.setLocationRelativeTo(null);
    }

    private void initComponents() {
        // Server config
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        txtServerIP = new javax.swing.JTextField();
        txtSQLUser = new javax.swing.JTextField();
        txtSQLPass = new javax.swing.JPasswordField();
        btnConnect = new javax.swing.JButton();
        lblStatus = new javax.swing.JLabel();
        
        // Login
        jPanel2 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        txtPassword = new javax.swing.JPasswordField();
        btnSignIn = new javax.swing.JButton();
        btnRegister = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Hệ thống thi trắc nghiệm");
        setResizable(false);
        getContentPane().setBackground(Theme.SURFACE);

        // Panel Server Config
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(
            javax.swing.BorderFactory.createLineBorder(Theme.PRIMARY, 2),
            "1. Cấu hình kết nối Server", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new java.awt.Font("Tahoma", 1, 12), Theme.PRIMARY));
        jPanel1.setBackground(Theme.CARD);

        jLabel1.setText("Server IP:");
        jLabel1.setForeground(Theme.TEXT_PRIMARY);
        jLabel2.setText("SQL User:");
        jLabel2.setForeground(Theme.TEXT_PRIMARY);
        jLabel3.setText("SQL Pass:");
        jLabel3.setForeground(Theme.TEXT_PRIMARY);

        txtServerIP.setText("localhost");
        txtServerIP.setToolTipText("Nhập IP máy chạy Server (VD: 192.168.1.100)");
        txtServerIP.setBackground(Color.WHITE);
        
        txtSQLUser.setText("sa");
        txtSQLUser.setBackground(Color.WHITE);
        txtSQLPass.setText("123");
        txtSQLPass.setBackground(Color.WHITE);

        btnConnect.setText("Kết nối");
        Theme.styleButton(btnConnect, Theme.SUCCESS);
        btnConnect.addActionListener(evt -> btnConnectActionPerformed(evt));

        lblStatus.setText("Chưa kết nối");
        lblStatus.setForeground(Theme.TEXT_MUTED);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createSequentialGroup()
                .addGap(15)
                .addGroup(jPanel1Layout.createParallelGroup()
                    .addComponent(jLabel1)
                    .addComponent(jLabel2)
                    .addComponent(jLabel3))
                .addGap(10)
                .addGroup(jPanel1Layout.createParallelGroup()
                    .addComponent(txtServerIP, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSQLUser, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSQLPass, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15)
                .addGroup(jPanel1Layout.createParallelGroup()
                    .addComponent(btnConnect, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblStatus))
                .addGap(15));
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createSequentialGroup()
                .addGap(10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtServerIP)
                    .addComponent(btnConnect))
                .addGap(10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtSQLUser)
                    .addComponent(lblStatus))
                .addGap(10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtSQLPass))
                .addGap(10));

        // Panel Login
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(
            javax.swing.BorderFactory.createLineBorder(Theme.PRIMARY, 2),
            "2. Đăng nhập tài khoản", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
            javax.swing.border.TitledBorder.DEFAULT_POSITION,
            new java.awt.Font("Tahoma", 1, 12), Theme.PRIMARY));
        jPanel2.setBackground(Theme.CARD);

        jLabel4.setText("Username:");
        jLabel4.setForeground(Theme.TEXT_PRIMARY);
        jLabel5.setText("Password:");
        jLabel5.setForeground(Theme.TEXT_PRIMARY);

        txtUsername.setText("TIEN");
        txtUsername.setBackground(Color.WHITE);
        txtPassword.setText("123456");
        txtPassword.setBackground(Color.WHITE);

        btnSignIn.setText("Đăng nhập");
        btnSignIn.setFont(new java.awt.Font("Tahoma", 1, 12));
        btnSignIn.setEnabled(false); // Disable until connected
        Theme.styleButton(btnSignIn, Theme.PRIMARY);
        btnSignIn.addActionListener(evt -> btnSignInActionPerformed(evt));

        btnRegister.setText("Đăng ký");
        btnRegister.setFont(new java.awt.Font("Tahoma", 0, 12));
        btnRegister.setEnabled(false);
        Theme.styleButton(btnRegister, Theme.ACCENT);
        btnRegister.addActionListener(evt -> btnRegisterActionPerformed(evt));

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
        jPanel2Layout.createSequentialGroup()
                .addGap(15)
                .addGroup(jPanel2Layout.createParallelGroup()
                    .addComponent(jLabel4)
                    .addComponent(jLabel5))
                .addGap(10)
                .addGroup(jPanel2Layout.createParallelGroup()
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtPassword, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnSignIn, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10)
                        .addComponent(btnRegister, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(15));
        jPanel2Layout.setVerticalGroup(
        jPanel2Layout.createSequentialGroup()
                .addGap(10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtUsername))
                .addGap(10)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtPassword))
                .addGap(15)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnSignIn)
                    .addComponent(btnRegister))
                .addGap(10));

        // Main Layout
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createSequentialGroup()
                .addGap(20)
                .addGroup(layout.createParallelGroup()
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20));
        layout.setVerticalGroup(
            layout.createSequentialGroup()
                .addGap(15)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15));

        pack();
    }

    private void btnConnectActionPerformed(java.awt.event.ActionEvent evt) {
        String serverIP = txtServerIP.getText().trim();
        String sqlUser = txtSQLUser.getText().trim();
        String sqlPass = new String(txtSQLPass.getPassword());

        if (serverIP.isEmpty() || sqlUser.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            // Lưu thông tin vào Main
            Main.serverIP = serverIP;
            Main.serverPort = port;
            Main.sqlUser = sqlUser;
            Main.sqlPass = sqlPass;
            
            // Test kết nối đến Server
            client = new Socket(serverIP, port);
            dataOutputStream = new DataOutputStream(client.getOutputStream());
            objectInputStream = new ObjectInputStream(client.getInputStream());

            // Gửi lệnh test connection với SQL credentials
            dataOutputStream.writeUTF("testconnection");
            dataOutputStream.writeUTF(sqlUser);
            dataOutputStream.writeUTF(sqlPass);

            String result = (String) objectInputStream.readObject();
            client.close();
            
            if ("SUCCESS".equals(result)) {
                lblStatus.setText("✓ Đã kết nối!");
                lblStatus.setForeground(new java.awt.Color(0, 153, 0));
                btnSignIn.setEnabled(true);
                btnRegister.setEnabled(true);
                btnConnect.setEnabled(false);
                txtServerIP.setEnabled(false);
                txtSQLUser.setEnabled(false);
                txtSQLPass.setEnabled(false);
                javax.swing.JOptionPane.showMessageDialog(this, "Kết nối thành công!\nBạn có thể đăng nhập.", "Thành công", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            } else {
                lblStatus.setText("✗ Lỗi SQL!");
                lblStatus.setForeground(java.awt.Color.RED);
                javax.swing.JOptionPane.showMessageDialog(this, "Sai username/password SQL Server!", "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException ex) {
            lblStatus.setText("✗ Không kết nối được!");
            lblStatus.setForeground(java.awt.Color.RED);
            javax.swing.JOptionPane.showMessageDialog(this, 
                "Không thể kết nối đến Server!\n\nKiểm tra:\n- Server đã chạy chưa?\n- IP: " + serverIP + "\n- Port: " + port, 
                "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(FormSignIn.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void btnSignInActionPerformed(java.awt.event.ActionEvent evt) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        try {
            client = new Socket(Main.serverIP, Main.serverPort);
            dataInputStream = new DataInputStream(client.getInputStream());
            dataOutputStream = new DataOutputStream(client.getOutputStream());
            objectInputStream = new ObjectInputStream(client.getInputStream());

            dataOutputStream.writeUTF("signin");
            dataOutputStream.writeUTF(username);
            dataOutputStream.writeUTF(password);

            Main.student = (Student) objectInputStream.readObject();
            
            if (Main.student != null && Main.student.getStudentId() != null && !Main.student.getStudentId().isEmpty()) {
                System.out.println("Đăng nhập thành công: " + Main.student.getStudentId());
                
                if (Main.student.getStudentId().startsWith("GV")) {
                    new FormTeacher().setVisible(true);
                } else {
                    new FormBeginTest().setVisible(true);
                }
                this.dispose();
            } else {
                javax.swing.JOptionPane.showMessageDialog(this, "Sai tên đăng nhập hoặc mật khẩu!", "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            
            client.close();
        } catch (IOException | ClassNotFoundException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Lỗi kết nối: " + ex.getMessage(), "Lỗi", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btnRegisterActionPerformed(java.awt.event.ActionEvent evt) {
        // Mở form đăng ký, dùng lại serverIP/serverPort đã cấu hình trong Main
        new FormRegister().setVisible(true);
    }

    // Variables
    private javax.swing.JButton btnConnect, btnSignIn, btnRegister;
    private javax.swing.JLabel jLabel1, jLabel2, jLabel3, jLabel4, jLabel5, lblStatus;
    private javax.swing.JPanel jPanel1, jPanel2;
    private javax.swing.JPasswordField txtPassword, txtSQLPass;
    private javax.swing.JTextField txtServerIP, txtSQLUser, txtUsername;
}
