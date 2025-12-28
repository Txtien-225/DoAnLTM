package Views;

import java.time.format.DateTimeFormatter;
import javax.swing.*;
import java.awt.*;

public class FormResult extends javax.swing.JFrame {

    public FormResult() {
        initComponents();
        this.setLocationRelativeTo(null);
        loadData();
    }

    private void loadData() {
        if (Main.student != null) {
            txtName.setText(Main.student.getStudentName());
        }
        if (Main.test != null) {
            int score = Main.test.getScore();
            int correct = score / 10;
            txtScore.setText(String.valueOf(score));
            txtRight.setText(String.valueOf(correct) + "/10");
            txtDate.setText(Main.test.getDatetime().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            txtLevel.setText(Main.test.getLevel());
            
            // Color based on score
            if (score >= 80) {
                lblScoreValue.setForeground(new Color(0, 153, 0));
            } else if (score >= 50) {
                lblScoreValue.setForeground(new Color(255, 153, 0));
            } else {
                lblScoreValue.setForeground(new Color(204, 0, 0));
            }
            lblScoreValue.setText(score + " diem");
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Ket qua thi");
        setResizable(false);
        getContentPane().setBackground(Theme.SURFACE);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Theme.PRIMARY);
        headerPanel.setPreferredSize(new Dimension(450, 60));
        
        JLabel lblTitle = new JLabel("KET QUA BAI THI");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // Result Panel
        JPanel resultPanel = new JPanel();
        resultPanel.setBackground(Theme.CARD);
        resultPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.PRIMARY, 2),
            BorderFactory.createEmptyBorder(20, 30, 20, 30)));
        resultPanel.setLayout(new GridLayout(5, 2, 15, 15));

        resultPanel.add(createLabel("Ho va ten:"));
        txtName = new JTextField();
        txtName.setEditable(false);
        txtName.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtName.setBackground(Color.WHITE);
        txtName.setForeground(Theme.TEXT_PRIMARY);
        resultPanel.add(txtName);

        resultPanel.add(createLabel("Ngay thi:"));
        txtDate = new JTextField();
        txtDate.setEditable(false);
        txtDate.setBackground(Color.WHITE);
        txtDate.setForeground(Theme.TEXT_PRIMARY);
        resultPanel.add(txtDate);

        resultPanel.add(createLabel("Trinh do:"));
        txtLevel = new JTextField();
        txtLevel.setEditable(false);
        txtLevel.setBackground(Color.WHITE);
        txtLevel.setForeground(Theme.TEXT_PRIMARY);
        resultPanel.add(txtLevel);

        resultPanel.add(createLabel("So cau dung:"));
        txtRight = new JTextField();
        txtRight.setEditable(false);
        txtRight.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtRight.setBackground(Color.WHITE);
        txtRight.setForeground(Theme.TEXT_PRIMARY);
        resultPanel.add(txtRight);

        resultPanel.add(createLabel("Diem:"));
        txtScore = new JTextField();
        txtScore.setEditable(false);
        txtScore.setFont(new Font("Tahoma", Font.BOLD, 14));
        txtScore.setBackground(Color.WHITE);
        txtScore.setForeground(Theme.TEXT_PRIMARY);
        resultPanel.add(txtScore);

        // Score Display
        JPanel scorePanel = new JPanel();
        scorePanel.setBackground(Theme.SURFACE);
        lblScoreValue = new JLabel("0 diem");
        lblScoreValue.setFont(new Font("Tahoma", Font.BOLD, 36));
        scorePanel.add(lblScoreValue);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Theme.SURFACE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));

        JButton btnOK = new JButton("Tiep tuc thi");
        btnOK.setFont(new Font("Tahoma", Font.BOLD, 12));
        Theme.styleButton(btnOK, Theme.PRIMARY);
        btnOK.setPreferredSize(new Dimension(130, 35));
        btnOK.addActionListener(e -> {
            new FormBeginTest().setVisible(true);
            dispose();
        });

        JButton btnLogout = new JButton("Dang xuat");
        btnLogout.setFont(new Font("Tahoma", Font.BOLD, 12));
        Theme.styleButton(btnLogout, Theme.DANGER);
        btnLogout.setPreferredSize(new Dimension(130, 35));
        btnLogout.addActionListener(e -> {
            Main.student = null;
            Main.test = null;
            new FormSignIn().setVisible(true);
            dispose();
        });

        buttonPanel.add(btnOK);
        buttonPanel.add(btnLogout);

        // Center Panel
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Theme.SURFACE);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 30, 10, 30));
        centerPanel.add(scorePanel);
        centerPanel.add(Box.createVerticalStrut(15));
        centerPanel.add(resultPanel);

        // Layout
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(450, 550);
    }

    private JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lbl.setForeground(Theme.TEXT_PRIMARY);
        return lbl;
    }

    private JTextField txtName, txtDate, txtLevel, txtRight, txtScore;
    private JLabel lblScoreValue;
}
