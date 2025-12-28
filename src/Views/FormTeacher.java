package Views;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import javax.swing.*;
import java.awt.*;

public class FormTeacher extends javax.swing.JFrame {

    Socket client;
    DataOutputStream dataOutputStream;
    ObjectInputStream objectInputStream;
    int port = Main.serverPort;
    String host = Main.serverIP;

    public FormTeacher() {
        initComponents();
        this.setLocationRelativeTo(null);
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Quan ly cau hoi - Giao vien");
        setResizable(false);
        getContentPane().setBackground(new Color(240, 248, 255));

        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(0, 102, 153));
        headerPanel.setPreferredSize(new Dimension(600, 70));
        headerPanel.setLayout(new BorderLayout());
        
        JLabel lblTitle = new JLabel("   QUAN LY CAU HOI - GIAO VIEN");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        
        JLabel lblUser = new JLabel("Xin chao: " + (Main.student != null ? Main.student.getStudentName() : "Giao vien") + "   ");
        lblUser.setFont(new Font("Tahoma", Font.ITALIC, 12));
        lblUser.setForeground(Color.WHITE);
        headerPanel.add(lblUser, BorderLayout.EAST);

        JPanel questionPanel = new JPanel();
        questionPanel.setBackground(Color.WHITE);
        questionPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(0, 153, 76), 2),
            "Them cau hoi moi", 0, 0, new Font("Tahoma", Font.BOLD, 14), new Color(0, 153, 76)));
        questionPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        questionPanel.add(createLabel("Noi dung cau hoi:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextArea txtQuestion = new JTextArea(3, 35);
        txtQuestion.setLineWrap(true);
        txtQuestion.setWrapStyleWord(true);
        txtQuestion.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollQuestion = new JScrollPane(txtQuestion);
        questionPanel.add(scrollQuestion, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        questionPanel.add(createLabel("Dap an A:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField txtA = new JTextField(35);
        questionPanel.add(txtA, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 1;
        questionPanel.add(createLabel("Dap an B:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField txtB = new JTextField(35);
        questionPanel.add(txtB, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 1;
        questionPanel.add(createLabel("Dap an C:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField txtC = new JTextField(35);
        questionPanel.add(txtC, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 1;
        questionPanel.add(createLabel("Dap an D:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField txtD = new JTextField(35);
        questionPanel.add(txtD, gbc);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 1;
        questionPanel.add(createLabel("Dap an dung:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> cboCorrect = new JComboBox<>(new String[]{"A", "B", "C", "D"});
        cboCorrect.setPreferredSize(new Dimension(80, 25));
        questionPanel.add(cboCorrect, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        questionPanel.add(createLabel("Trinh do:"), gbc);
        gbc.gridx = 1;
        JComboBox<String> cboLevel = new JComboBox<>(new String[]{"A - Co ban", "B - Trung binh", "C - Nang cao"});
        cboLevel.setPreferredSize(new Dimension(150, 25));
        questionPanel.add(cboLevel, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(240, 248, 255));
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));

        JButton btnAdd = createButton("Them cau hoi", new Color(0, 153, 76));
        btnAdd.addActionListener(e -> {
            String question = txtQuestion.getText().trim();
            String ansA = txtA.getText().trim();
            String ansB = txtB.getText().trim();
            String ansC = txtC.getText().trim();
            String ansD = txtD.getText().trim();
            String correct = (String) cboCorrect.getSelectedItem();
            String level = ((String) cboLevel.getSelectedItem()).substring(0, 1);

            if (question.isEmpty() || ansA.isEmpty() || ansB.isEmpty() || ansC.isEmpty() || ansD.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Vui long dien day du thong tin!", "Loi", JOptionPane.WARNING_MESSAGE);
                return;
            }

            addQuestion(question, ansA, ansB, ansC, ansD, correct, level);
            txtQuestion.setText("");
            txtA.setText("");
            txtB.setText("");
            txtC.setText("");
            txtD.setText("");
        });

        JButton btnClear = createButton("Xoa form", new Color(255, 153, 0));
        btnClear.addActionListener(e -> {
            txtQuestion.setText("");
            txtA.setText("");
            txtB.setText("");
            txtC.setText("");
            txtD.setText("");
        });

        JButton btnStats = createButton("Xem thanh tich", new Color(0, 102, 204));
        btnStats.addActionListener(e -> {
            new FormStats(true).setVisible(true); // true = từ giáo viên
        });

        JButton btnLogout = createButton("Dang xuat", new Color(204, 0, 0));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Ban co chac muon dang xuat?", "Xac nhan", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Main.student = null;
                new FormSignIn().setVisible(true);
                dispose();
            }
        });

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnStats);
        buttonPanel.add(btnLogout);

        setLayout(new BorderLayout(10, 10));
        add(headerPanel, BorderLayout.NORTH);
        
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(new Color(240, 248, 255));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        centerPanel.add(questionPanel);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(620, 520);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 13));
        return lbl;
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Tahoma", Font.BOLD, 12));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(140, 35));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void addQuestion(String question, String ansA, String ansB, String ansC, String ansD, String correct, String level) {
        try {
            client = new Socket(host, port);
            dataOutputStream = new DataOutputStream(client.getOutputStream());
            objectInputStream = new ObjectInputStream(client.getInputStream());

            dataOutputStream.writeUTF("addquestion");
            // Thứ tự tham số phải trùng với phía Server:
            // magv, noidung, A, B, C, D, dapan, trinhdo
            String magv = Main.student != null ? Main.student.getStudentId() : "GV01";
            dataOutputStream.writeUTF(magv);
            dataOutputStream.writeUTF(question);
            dataOutputStream.writeUTF(ansA);
            dataOutputStream.writeUTF(ansB);
            dataOutputStream.writeUTF(ansC);
            dataOutputStream.writeUTF(ansD);
            dataOutputStream.writeUTF(correct);
            dataOutputStream.writeUTF(level);

            String result = (String) objectInputStream.readObject();
            client.close();

            if ("SUCCESS".equals(result)) {
                JOptionPane.showMessageDialog(this, "Them cau hoi thanh cong!", "Thanh cong", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Them cau hoi that bai!", "Loi", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Loi: " + ex.getMessage(), "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
