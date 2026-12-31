import java.awt.*;
import javax.swing.*;

/** Shared colours and fonts so every screen looks the same. */
public final class UIStyle {
    public static final Color PRIMARY = new Color(0x12544F);
    public static final Color DANGER = new Color(0xA8322D);
    public static final Color NEUTRAL = new Color(0x55636B);
    public static final Color BACKGROUND = new Color(0xF3F6F5);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 22);
    public static final Font TEXT = new Font("SansSerif", Font.PLAIN, 14);

    private UIStyle() { }

    public static JButton button(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(TEXT.deriveFont(Font.BOLD));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return b;
    }
}
