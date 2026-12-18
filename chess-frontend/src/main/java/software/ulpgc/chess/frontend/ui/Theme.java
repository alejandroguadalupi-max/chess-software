package software.ulpgc.chess.frontend.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;

final class Theme {
    static final Color BACKGROUND = new Color(244, 241, 235);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(222, 216, 204);
    static final Color TEXT = new Color(38, 36, 33);
    static final Color MUTED = new Color(120, 113, 104);
    static final Color ACCENT = new Color(46, 107, 84);
    static final Color DANGER = new Color(176, 58, 46);
    static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    static final Color DARK_SQUARE = new Color(181, 136, 99);
    static final Color SELECTED = new Color(246, 246, 105, 170);
    static final Color LAST_MOVE = new Color(205, 210, 106, 140);
    static final Color TARGET = new Color(20, 85, 30, 110);
    static final Color CHECK = new Color(220, 50, 47, 170);
    static final Color ONLINE = new Color(46, 160, 67);
    static final Color OFFLINE = new Color(170, 165, 158);

    static final Font TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    static final Font HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 15);
    static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    static final Font BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 13);
    static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 11);
    static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 13);

    private Theme() {
    }

    static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(BOLD);
        button.setFocusPainted(false);
        button.setMargin(new Insets(4, 8, 4, 8));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    static JButton primaryButton(String text) {
        JButton button = button(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setOpaque(true);
        button.setBorderPainted(false);
        return button;
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    static <T extends JComponent> T card(T component, String title) {
        component.setBackground(SURFACE);
        component.setOpaque(true);
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(BorderFactory.createEmptyBorder(), title, 0, 0, HEADING, TEXT),
                        BorderFactory.createEmptyBorder(4, 10, 10, 10))));
        return component;
    }
}
