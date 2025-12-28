package Views;

import Models.Record;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class FormRecord extends javax.swing.JFrame {

    public FormRecord() {
        initComponents();
        this.setLocationRelativeTo(null);
        loadData();
    }

    private void loadData() {
        txtName.setText(Main.student != null ? Main.student.getStudentName() : "");

        if (Main.student != null && Main.student.getRecords() != null && !Main.student.getRecords().isEmpty()) {
            DefaultTableModel dtm = (DefaultTableModel) table.getModel();

            for (Record r : Main.student.getRecords()) {
                String date = r.getDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                String time = r.getTime().format(DateTimeFormatter.ofPattern("HH:mm"));
                String level = r.getLevel();
                int score = r.getScore();
                String subject = r.getSubjectName() != null ? r.getSubjectName() : "JAVA";

                dtm.addRow(new Object[]{date, time, subject, level, score});
            }
        }
    }

    private void initComponents() {
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Lich su thi");
        setResizable(false);
        getContentPane().setBackground(Theme.SURFACE);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(Theme.PRIMARY);
        headerPanel.setPreferredSize(new Dimension(600, 60));
        
        JLabel lblTitle = new JLabel("LICH SU THI");
        lblTitle.setFont(new Font("Tahoma", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle);

        // Info Panel
        JPanel infoPanel = new JPanel();
        infoPanel.setBackground(Theme.SURFACE);
        infoPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 10));
        
        JLabel lblName = new JLabel("Ho va ten:");
        lblName.setFont(new Font("Tahoma", Font.PLAIN, 13));
        lblName.setForeground(Theme.TEXT_PRIMARY);
        infoPanel.add(lblName);
        
        txtName = new JTextField(20);
        txtName.setEditable(false);
        txtName.setFont(new Font("Tahoma", Font.BOLD, 13));
        txtName.setBackground(Color.WHITE);
        txtName.setForeground(Theme.TEXT_PRIMARY);
        infoPanel.add(txtName);

        // Table
        table = new JTable();
        table.setModel(new DefaultTableModel(
            new Object [][] {},
            new String [] {"NGAY THI", "GIO THI", "MON HOC", "TRINH DO", "DIEM"}
        ) {
            boolean[] canEdit = new boolean [] {false, false, false, false, false};
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit[columnIndex];
            }
        });
        table.setRowHeight(25);
        table.setFont(new Font("Tahoma", Font.PLAIN, 12));
        
        // Thiết lập table header với màu nền và chữ rõ ràng
        javax.swing.table.JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Tahoma", Font.BOLD, 12));
        header.setBackground(Theme.PRIMARY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        
        // Tạo custom renderer cho header để đảm bảo màu nền hiển thị đúng
        javax.swing.table.DefaultTableCellRenderer headerRenderer = new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBackground(Theme.PRIMARY);
                setForeground(Color.WHITE);
                setFont(new Font("Tahoma", Font.BOLD, 12));
                setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
                setOpaque(true);
                setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
                return this;
            }
        };
        // Đặt renderer mặc định cho header
        header.setDefaultRenderer(headerRenderer);
        // Áp dụng renderer cho tất cả các cột trong header
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }
        
        table.setBackground(Color.WHITE);
        table.setForeground(Theme.TEXT_PRIMARY);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(560, 200));
        scrollPane.getViewport().setBackground(Color.WHITE);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(Theme.SURFACE);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 15));

        JButton btnBack = new JButton("Quay lai");
        btnBack.setFont(new Font("Tahoma", Font.BOLD, 12));
        Theme.styleButton(btnBack, Theme.PRIMARY);
        btnBack.setPreferredSize(new Dimension(120, 35));
        btnBack.addActionListener(e -> {
            new FormBeginTest().setVisible(true);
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

        // Center Panel
        JPanel centerPanel = new JPanel();
        centerPanel.setBackground(Theme.SURFACE);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        centerPanel.add(infoPanel);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(scrollPane);

        // Layout
        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setSize(600, 420);
    }

    private JTable table;
    private JTextField txtName;
}
