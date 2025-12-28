package Views;

import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.ColorUIResource;

/**
 * Bảng màu và hàm áp dụng theme chung cho toàn bộ giao diện.
 */
public final class Theme {

    public static final Color PRIMARY = new Color(24, 110, 190);
    public static final Color PRIMARY_DARK = new Color(16, 83, 150);
    public static final Color ACCENT = new Color(255, 176, 81);
    public static final Color SUCCESS = new Color(0, 158, 96);
    public static final Color DANGER = new Color(210, 63, 63);

    // Nền thống nhất, nhẹ mắt
    public static final Color SURFACE = new Color(232, 239, 247);
    public static final Color CARD = new Color(221, 231, 244);
    public static final Color TEXT_PRIMARY = new Color(33, 45, 62);
    public static final Color TEXT_MUTED = new Color(96, 113, 135);

    private Theme() {
    }

    /**
     * Thiết lập màu mặc định cho các control Swing để giao diện dịu mắt hơn.
     * Nên gọi sau khi setLookAndFeel.
     */
    public static void apply() {
        UIManager.put("control", SURFACE);
        UIManager.put("Panel.background", new ColorUIResource(SURFACE));
        UIManager.put("OptionPane.background", new ColorUIResource(SURFACE));
        UIManager.put("OptionPane.messageForeground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("OptionPane.messageFont", new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 12));
        UIManager.put("Label.foreground", new ColorUIResource(TEXT_PRIMARY));

        UIManager.put("nimbusBase", new ColorUIResource(PRIMARY));
        UIManager.put("nimbusBlueGrey", new ColorUIResource(CARD));
        UIManager.put("nimbusLightBackground", new ColorUIResource(SURFACE));

        UIManager.put("Button.background", new ColorUIResource(PRIMARY));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.focus", new ColorUIResource(new Color(0, 0, 0, 40)));
        UIManager.put("Button.disabledText", new ColorUIResource(new Color(240, 240, 240)));
        UIManager.put("Button.select", new ColorUIResource(PRIMARY_DARK));
        
        // Thiết lập màu chữ cho tất cả text components (bao gồm buttons trong OptionPane)
        // Điều này đảm bảo chữ có màu đậm và dễ đọc trên nền sáng
        UIManager.put("controlText", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("textText", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("textForeground", new ColorUIResource(TEXT_PRIMARY));
        
        // Thiết lập màu cho các nút trong OptionPane để chữ có thể nhìn thấy rõ
        UIManager.put("OptionPane.buttonFont", new java.awt.Font("Tahoma", java.awt.Font.PLAIN, 12));
        // Đảm bảo nút có màu chữ đậm (màu TEXT_PRIMARY là màu đen đậm)
        UIManager.put("OptionPane.buttonForeground", new ColorUIResource(TEXT_PRIMARY));
        // Thiết lập màu nền của button trong OptionPane (màu trắng để tương phản với chữ đen)
        UIManager.put("OptionPane.buttonBackground", Color.WHITE);

        UIManager.put("TextField.background", Color.WHITE);
        UIManager.put("TextField.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("PasswordField.background", Color.WHITE);
        UIManager.put("PasswordField.foreground", new ColorUIResource(TEXT_PRIMARY));
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", new ColorUIResource(TEXT_PRIMARY));
        
        // Thiết lập màu cho Table Header để chữ hiển thị rõ ràng
        UIManager.put("TableHeader.background", new ColorUIResource(PRIMARY));
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.font", new java.awt.Font("Tahoma", java.awt.Font.BOLD, 12));

        Border paddedBorder = BorderFactory.createCompoundBorder(
                new LineBorder(new Color(210, 220, 232)),
                new EmptyBorder(4, 6, 4, 6));
        UIManager.put("TextField.border", paddedBorder);
        UIManager.put("PasswordField.border", paddedBorder);
        UIManager.put("ComboBox.border", new LineBorder(new Color(210, 220, 232)));
    }

    /**
     * Style mặc định cho JButton để giữ màu nền/ký tự rõ ràng.
     */
    public static void styleButton(javax.swing.JButton btn, Color bg) {
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(true);
        btn.setFocusPainted(false);
        btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }
}

