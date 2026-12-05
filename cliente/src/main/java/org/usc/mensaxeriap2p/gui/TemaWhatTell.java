package org.usc.mensaxeriap2p.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;

//Paleta, estilos e iconos compartidos
public class TemaWhatTell {

    // ==================== PALETA NEON CYBERPUNK (ROJO / BURDEOS) ====================
    public static final Color BG_VOID        = new Color(0x09, 0x05, 0x07);
    public static final Color BG_BURGUNDY    = new Color(0x19, 0x06, 0x0B);
    public static final Color BG_PANEL       = new Color(0x22, 0x09, 0x10);
    public static final Color BG_CARD        = new Color(0x2D, 0x0C, 0x15);
    public static final Color NEON_RED       = new Color(0xFF, 0x1E, 0x42);
    public static final Color NEON_CRIMSON   = new Color(0xD9, 0x0B, 0x2C);
    public static final Color NEON_GLOW      = new Color(0xFF, 0x4D, 0x6D);
    public static final Color TEXT_PRIMARY   = new Color(0xFA, 0xF0, 0xF2);
    public static final Color TEXT_MUTED     = new Color(0xB8, 0x8A, 0x94);
    public static final Color SUCCESS_NEON   = new Color(0x2E, 0xE5, 0x9D);

    public static final Font FONT_TITLE      = new Font("Consolas", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE   = new Font("Consolas", Font.BOLD, 15);
    public static final Font FONT_BODY       = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD       = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL      = new Font("SansSerif", Font.PLAIN, 11);

    public static JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);
        return lbl;
    }

    public static JTextField crearInputTexto(String placeholder) {
        JTextField tf = new JTextField();
        tf.setBackground(BG_CARD);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(NEON_RED);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NEON_CRIMSON, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        aplicarPlaceholder(tf, placeholder);
        return tf;
    }

    public static JPasswordField crearInputPassword(String placeholder) {
        JPasswordField pf = new JPasswordField();
        pf.setBackground(BG_CARD);
        pf.setForeground(TEXT_PRIMARY);
        pf.setCaretColor(NEON_RED);
        pf.setFont(FONT_BODY);
        pf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NEON_CRIMSON, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        pf.setToolTipText(placeholder);
        return pf;
    }

    public static JButton crearBotonNeon(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FONT_BOLD);
        btn.setForeground(TEXT_PRIMARY);
        btn.setBackground(NEON_CRIMSON);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NEON_RED, 1, true),
                new EmptyBorder(8, 14, 8, 14)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(FONT_BODY);
        btn.setForeground(NEON_GLOW);
        btn.setBackground(BG_CARD);
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NEON_CRIMSON, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JButton crearBotonTresPuntos() {
        JButton btn = new JButton("⋮");
        btn.setFont(new Font("SansSerif", Font.BOLD, 18));
        btn.setForeground(NEON_GLOW);
        btn.setBackground(BG_CARD);
        btn.setBorder(new LineBorder(NEON_CRIMSON, 1, true));
        btn.setPreferredSize(new Dimension(34, 34));
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JMenuItem crearItemMenu(String texto) {
        JMenuItem item = new JMenuItem(texto);
        item.setFont(FONT_BODY);
        item.setBackground(BG_CARD);
        item.setForeground(TEXT_PRIMARY);
        item.setBorder(new EmptyBorder(6, 12, 6, 12));
        return item;
    }

    public static void aplicarPlaceholder(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(TEXT_MUTED);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(TEXT_PRIMARY);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(TEXT_MUTED);
                }
            }
        });
    }

    //Para evitar HTML injection:
    public static String escaparHtml(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\n", "<br>");
    }

    // ==================== ICONOS CUSTOM ====================
    public static class IconoAvatar implements Icon {
        private final Color colorBorde;
        private final int size;

        public IconoAvatar(Color colorBorde, int size) {
            this.colorBorde = colorBorde;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(BG_VOID);
            g2.fillOval(x, y, size, size);
            g2.setColor(colorBorde);
            g2.setStroke(new BasicStroke(2f));
            g2.drawOval(x + 1, y + 1, size - 2, size - 2);

            int headR = Math.max(6, size / 4);
            g2.fillOval(x + (size - headR) / 2, y + size / 4, headR, headR);
            g2.fillArc(x + size / 5, y + (size * 5) / 8, (size * 3) / 5, size / 2, 0, 180);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    public static class IconoLupa implements Icon {
        private final Color color;
        private final int size;

        public IconoLupa(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f));
            int r = (size * 2) / 3;
            g2.drawOval(x + 1, y + 1, r, r);
            g2.drawLine(x + r, y + r, x + size - 1, y + size - 1);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    public static class IconoAvionPapel implements Icon {
        private final Color color;
        private final int size;

        public IconoAvionPapel(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            Path2D path = new Path2D.Double();
            path.moveTo(x + 2, y + 2);
            path.lineTo(x + size - 1, y + size / 2.0);
            path.lineTo(x + 2, y + size - 2);
            path.lineTo(x + size * 0.35, y + size / 2.0);
            path.closePath();
            g2.fill(path);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }
}