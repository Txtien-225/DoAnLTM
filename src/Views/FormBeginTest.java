/*
 * Form bắt đầu thi - Giao diện đẹp
 */
package Views;

import Models.Exam;
import Models.Record;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import java.awt.*;

public class FormBeginTest extends javax.swing.JFrame {

    Socket client;
    DataOutputStream dataOutputStream;
    ObjectInputStream objectInputStream;
    int port = Main.serverPort;
    String host = Main.serverIP;

    public FormBeginTest() {
        initComponents();
        this.setLocationRelativeTo(null);
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Hệ thống thi trắc nghiệm");
        setResizable(false);
        getContentPane().setBackground(Theme.SURFACE);

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Theme.PRIMARY);
        headerPanel.setPreferredSize(new Dimension(650, 60));
        
        JLabel lblTitle = new JLabel("HỆ THỐNG THI TRẮC NGHIỆM");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // User Info Panel
        JPanel userPanel = new JPanel();
        userPanel.setBackground(Theme.CARD);
        userPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Theme.PRIMARY, 2),
            "👤 Thông tin thí sinh", 0, 0, new Font("Tahoma", Font.BOLD, 12), Theme.PRIMARY));
        userPanel.setLayout(new GridLayout(3, 2, 10, 10));
        
        userPanel.add(createLabel("Họ và tên:"));
        JTextField txtName = new JTextField(Main.student != null ? Main.student.getStudentName() : "");
        txtName.setEditable(false);
        txtName.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtName.setBackground(Color.WHITE);
        userPanel.add(txtName);
        
        userPanel.add(createLabel("Ngày sinh:"));
        JTextField txtBirthday = new JTextField(Main.student != null && Main.student.getDateOfBirth() != null ? 
            Main.student.getDateOfBirth().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "");
        txtBirthday.setEditable(false);
        txtBirthday.setBackground(Color.WHITE);
        userPanel.add(txtBirthday);
        
        userPanel.add(createLabel("Địa chỉ:"));
        JTextField txtAddress = new JTextField(Main.student != null ? Main.student.getAddress() : "");
        txtAddress.setEditable(false);
        txtAddress.setBackground(Color.WHITE);
        userPanel.add(txtAddress);

        // Exam Options Panel
        JPanel examPanel = new JPanel();
        examPanel.setBackground(Theme.SURFACE);
        examPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Theme.ACCENT, 2),
            "📝 Tùy chọn thi", 0, 0, new Font("Tahoma", Font.BOLD, 12), Theme.ACCENT));
        examPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));
        
        JLabel lblLevel = new JLabel("Chọn trình độ:");
        lblLevel.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblLevel.setForeground(Theme.TEXT_PRIMARY);
        examPanel.add(lblLevel);
        
        ButtonGroup levelGroup = new ButtonGroup();
        JRadioButton levelA = new JRadioButton("A - Cơ bản");
        JRadioButton levelB = new JRadioButton("B - Trung bình");
        JRadioButton levelC = new JRadioButton("C - Nâng cao");
        levelA.setActionCommand("A");
        levelB.setActionCommand("B");
        levelC.setActionCommand("C");
        levelA.setSelected(true);
        levelA.setBackground(Theme.CARD);
        levelB.setBackground(Theme.CARD);
        levelC.setBackground(Theme.CARD);
        levelA.setOpaque(true);
        levelB.setOpaque(true);
        levelC.setOpaque(true);
        levelA.setForeground(Theme.TEXT_PRIMARY);
        levelB.setForeground(Theme.TEXT_PRIMARY);
        levelC.setForeground(Theme.TEXT_PRIMARY);
        levelGroup.add(levelA);
        levelGroup.add(levelB);
        levelGroup.add(levelC);
        examPanel.add(levelA);
        examPanel.add(levelB);
        examPanel.add(levelC);

        // Buttons Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Theme.SURFACE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 12, 12));

        JButton btnStart = createButton("🚀 Bắt đầu thi", Theme.SUCCESS);
        btnStart.addActionListener(e -> {
            String level = levelGroup.getSelection().getActionCommand();
            startExam(level);
        });

        JButton btnHistory = createButton("📋 Lịch sử thi", Theme.PRIMARY);
        btnHistory.addActionListener(e -> showHistory());

        JButton btnStats = createButton("🏆 Bảng xếp hạng", Theme.ACCENT);
        btnStats.addActionListener(e -> {
            new FormStats().setVisible(true);
            dispose();
        });

        JButton btnLogout = createButton("🚪 Đăng xuất", Theme.DANGER);
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Bạn có chắc muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Main.student = null;
                Main.test = null;
                new FormSignIn().setVisible(true);
                dispose();
            }
        });

        buttonPanel.add(btnStart);
        buttonPanel.add(btnHistory);
        buttonPanel.add(btnStats);
        buttonPanel.add(btnLogout);

        // Layout
        setLayout(new BorderLayout(10, 10));
        add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Theme.SURFACE);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        centerPanel.add(userPanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(examPanel);
        
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Mở rộng kích thước để hiển thị đầy đủ tất cả các nút
        setSize(650, 450);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lbl.setForeground(Theme.TEXT_PRIMARY);
        return lbl;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 12));
        Theme.styleButton(btn, bgColor);
        // Điều chỉnh kích thước button để hiển thị đầy đủ text
        btn.setPreferredSize(new Dimension(140, 38));
        return btn;
    }

    private void startExam(String level) {
        try {
            client = new Socket(host, port);
            dataOutputStream = new DataOutputStream(client.getOutputStream());
            objectInputStream = new ObjectInputStream(client.getInputStream());

            dataOutputStream.writeUTF("gettest");
            dataOutputStream.writeUTF(level);
            
            Main.test = new Exam();
            Main.test.setLevel(level);
            Main.test = (Exam) objectInputStream.readObject();
            Main.test.setDatetime(LocalDateTime.now());
            
            new FormTest().setVisible(true);
            dispose();
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + ex.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    @SuppressWarnings("unchecked")
    private void showHistory() {
        try {
            client = new Socket(host, port);
            dataOutputStream = new DataOutputStream(client.getOutputStream());
            objectInputStream = new ObjectInputStream(client.getInputStream());

            dataOutputStream.writeUTF("examhistories");
            dataOutputStream.writeUTF(Main.student.getStudentId());
            Main.student.setRecords((ArrayList<Record>) objectInputStream.readObject());

            new FormRecord().setVisible(true);
            dispose();
        } catch (IOException | ClassNotFoundException ex) {
            Logger.getLogger(FormBeginTest.class.getName()).log(Level.SEVERE, null, ex);
        }
    }
}
