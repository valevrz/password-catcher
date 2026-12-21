package catcher.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/** Farben, Schriften und Bauteile laut GUI-Prototyp. */
final class UiStyle {
    static final Color BLUE = new Color(64, 147, 201);        // Power-Up-Schild, UI-Highlight
    static final Color LIGHT_GREY = new Color(235, 237, 245); // Buttons
    static final Color BLACK = new Color(18, 18, 18);         // Text, Rahmen
    static final Color SUCCESS = new Color(204, 246, 222);    // sichere Passwörter
    static final Color WARNING = new Color(204, 63, 63);      // schwache Passwörter, Herzen, Schaden
    static final Color WEAK_FILL = new Color(250, 214, 214);  // helle Variante von WARNING für Karten
    static final Color MUTED = new Color(90, 90, 100);

    private static final String TITLE_FAMILY = pickTitleFamily();

    private UiStyle() { }

    /** Retro-Tech-Schrift */
    private static String pickTitleFamily() {
        try {
            Set<String> names = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidate : new String[] {"Orbitron", "Obitron", "Audiowide"}) {
                if (names.contains(candidate)) return candidate;
            }
        } catch (RuntimeException | Error e) {
            // Schriftenliste nicht verfügbar -> Standardschrift
        }
        return Font.SANS_SERIF;
    }

    static Font title(int size)  { return new Font(TITLE_FAMILY, Font.BOLD, size); }
    static Font number(int size) { return new Font(TITLE_FAMILY, Font.PLAIN, size); }
    static Font button()         { return new Font(TITLE_FAMILY, Font.BOLD, 15); }
    static Font mono(int size)   { return new Font(Font.MONOSPACED, Font.BOLD, size); }
    static Font label()          { return new Font(Font.SANS_SERIF, Font.PLAIN, 10); }
    static Font text(int size)   { return new Font(Font.SANS_SERIF, Font.PLAIN, size); }

    static void enableAntialiasing(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** Verkleinert die Schrift, bis der Text in die Breite passt. */
    static Font fit(Graphics2D g, String text, Font base, int maxWidth) {
        Font f = base;
        for (int size = base.getSize(); size > 8; size--) {
            f = base.deriveFont((float) size);
            FontMetrics fm = g.getFontMetrics(f);
            if (fm.stringWidth(text) <= maxWidth) break;
        }
        return f;
    }

    static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(font);
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }

    /** Kleine Trennlinie unter Überschriften. */
    static JComponent divider() {
        JPanel p = new JPanel();
        p.setBackground(BLACK);
        Dimension d = new Dimension(60, 2);
        p.setPreferredSize(d);
        p.setMaximumSize(d);
        p.setMinimumSize(d);
        p.setAlignmentX(Component.CENTER_ALIGNMENT);
        return p;
    }

    static Component gap(int height) { return Box.createRigidArea(new Dimension(0, height)); }

    /** Große, abgerundete Schaltfläche mit Hover- und Klick-Zustand. */
    static class StyledButton extends JButton {
        StyledButton(String text, Runnable action) {
            super(text);
            setFont(button());
            setForeground(BLACK);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            Dimension d = new Dimension(210, 90);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
            setAlignmentX(Component.CENTER_ALIGNMENT);
            addActionListener(e -> action.run());
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                enableAntialiasing(g);
                Color fill = LIGHT_GREY;
                if (getModel().isPressed()) {
                    fill = new Color(196, 202, 224);
                } else if (getModel().isRollover()) {
                    fill = new Color(218, 223, 242);
                }
                RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16);
                g.setColor(fill);
                g.fill(shape);
                g.setColor(BLACK);
                g.setStroke(new BasicStroke(1f));
                g.draw(shape);
            } finally {
                g.dispose();
            }
            super.paintComponent(graphics);
        }
    }

    /** Waagerechte Reihe aus Buttons, zentriert. */
    static JPanel buttonRow(JButton... buttons) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 0));
        for (JButton b : buttons) row.add(b);
        row.setAlignmentX(Component.CENTER_ALIGNMENT);
        return row;
    }

    static JPanel screen() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder());
        return p;
    }

    static JPanel column() {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        return col;
    }
}
