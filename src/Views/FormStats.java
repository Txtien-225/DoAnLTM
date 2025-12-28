package Views;

import java.io.DataOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.net.Socket;
import javax.swing.*;
import java.awt.*;

public class FormStats extends javax.swing.JFrame {

    Socket client;
    DataOutputStream dataOutputStream;
    ObjectInputStream objectInputStream;
    int port = Main.serverPort;
    String host = Main.serverIP;
    private boolean isFromTeacher = false; // Flag để biết mở từ giáo viên hay sinh viên

    public FormStats() {
        this(false);
    }

    public FormStats(boolean fromTeacher) {
        this.isFromTeacher = fromTeacher;
        initComponents();
        this.setLocationRelativeTo(null);
        loadTop3();
    }

    private void loadTop3() {
        loadTop3ForLevel("A", txtTop3A);
        loadTop3ForLevel("B", txtTop3B);
        loadTop3ForLevel("C", txtTop3C);
    }

    private void loadTop3ForLevel(String level, JTextArea txtArea) {
        try {
            client = new Socket(host, port);
            dataOutputStream = new DataOutputStream(client.getOutputStream());
            objectInputStream = new ObjectInputStream(client.getInputStream());

            dataOutputStream.writeUTF("getstats");
            dataOutputStream.writeUTF(level);

            String top3 = (String) objectInputStream.readObject();
            txtArea.setText(top3);

            client.close();
        } catch (IOException | ClassNotFoundException ex) {
            txtArea.setText("Chua co du lieu");
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Bang xep hang Top 3");
        setResizable(false);
        getContentPane().setBackground(Theme.SURFACE);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Theme.PRIMARY);
        headerPanel.setPreferredSize(new Dimension(900, 60));
        
        JLabel lblTitle = new JLabel("BANG XEP HANG TOP 3 THEO TRINH DO");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // Panels for each level
        JPanel levelsPanel = new JPanel();
        levelsPanel.setBackground(Theme.SURFACE);
        levelsPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));

        // Level A
        JPanel panelA = createLevelPanel("Trinh do A - Co ban", Theme.PRIMARY, Theme.CARD);
        txtTop3A = new JTextArea(6, 25);
        txtTop3A.setEditable(false);
        txtTop3A.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtTop3A.setBackground(Color.WHITE);
        txtTop3A.setForeground(Theme.TEXT_PRIMARY);
        txtTop3A.setLineWrap(true);
        txtTop3A.setWrapStyleWord(true);
        panelA.add(new JScrollPane(txtTop3A));
        levelsPanel.add(panelA);

        // Level B
        JPanel panelB = createLevelPanel("Trinh do B - Trung binh", Theme.ACCENT, new Color(255, 245, 220));
        txtTop3B = new JTextArea(6, 25);
        txtTop3B.setEditable(false);
        txtTop3B.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtTop3B.setBackground(Color.WHITE);
        txtTop3B.setForeground(Theme.TEXT_PRIMARY);
        txtTop3B.setLineWrap(true);
        txtTop3B.setWrapStyleWord(true);
        panelB.add(new JScrollPane(txtTop3B));
        levelsPanel.add(panelB);

        // Level C
        JPanel panelC = createLevelPanel("Trinh do C - Nang cao", Theme.DANGER, new Color(255, 230, 230));
        txtTop3C = new JTextArea(6, 25);
        txtTop3C.setEditable(false);
        txtTop3C.setFont(new Font("Tahoma", Font.PLAIN, 12));
        txtTop3C.setBackground(Color.WHITE);
        txtTop3C.setForeground(Theme.TEXT_PRIMARY);
        txtTop3C.setLineWrap(true);
        txtTop3C.setWrapStyleWord(true);
        panelC.add(new JScrollPane(txtTop3C));
        levelsPanel.add(panelC);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Theme.SURFACE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));

        JButton btnBack = new JButton("Quay lai");
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 12));
        Theme.styleButton(btnBack, Theme.PRIMARY);
        btnBack.setPreferredSize(new Dimension(120, 35));
        btnBack.addActionListener(e -> {
            if (isFromTeacher) {
                new FormTeacher().setVisible(true);
            } else {
                new FormBeginTest().setVisible(true);
            }
            dispose();
        });

        JButton btnLogout = new JButton("Dang xuat");
        btnLogout.setFont(new Font("Tahoma", Font.BOLD, 12));
        Theme.styleButton(btnLogout, Theme.DANGER);
        btnLogout.setPreferredSize(new Dimension(120, 35));
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Ban co chac muon dang xuat?", "Xac nhan", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                Main.student = null;
                Main.test = null;
                new FormSignIn().setVisible(true);
                dispose();
            }
        });

        buttonPanel.add(btnBack);
        buttonPanel.add(btnLogout);

        // Layout
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(levelsPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Mở rộng kích thước để hiển thị đầy đủ bảng xếp hạng
        setSize(900, 450);
    }

    private JPanel createLevelPanel(String title, Color borderColor, Color bgColor) {
        JPanel panel = new JPanel();
        panel.setBackground(bgColor);
        panel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(borderColor, 2),
            title, 0, 0, new Font("Tahoma", Font.BOLD, 12), borderColor));
        // Tăng kích thước panel để hiển thị đầy đủ hơn
        panel.setPreferredSize(new Dimension(260, 250));
        return panel;
    }

    private JTextArea txtTop3A, txtTop3B, txtTop3C;
}
