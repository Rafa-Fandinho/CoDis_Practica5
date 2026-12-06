package org.usc.mensaxeriap2p.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.function.Consumer;

import static org.usc.mensaxeriap2p.gui.TemaWhatTell.*;

public class PanelChat extends JPanel {
    private final String nombreAmigo;
    private final JLabel lblEstado;
    private final JLabel lblNoLeidos;
    private final JPanel contenedorMensajes;
    private final JScrollPane scrollMensajes;
    private final JTextField txtMensaje;
    private final JButton btnEnviar;

    public PanelChat(String nombreAmigo, String estadoInicial, Consumer<String> onEnviar) {
        super(new BorderLayout());
        this.nombreAmigo = nombreAmigo;
        setBackground(BG_VOID);

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setBackground(BG_BURGUNDY);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, NEON_RED),
                new EmptyBorder(10, 16, 10, 16)
        ));

        JLabel avatar = new JLabel(new IconoAvatar(NEON_RED, 40));

        JPanel infoUsuario = new JPanel();
        infoUsuario.setLayout(new BoxLayout(infoUsuario, BoxLayout.Y_AXIS));
        infoUsuario.setBackground(BG_BURGUNDY);

        JLabel lblNombre = new JLabel(nombreAmigo);
        lblNombre.setFont(FONT_SUBTITLE);
        lblNombre.setForeground(TEXT_PRIMARY);

        lblNoLeidos = new JLabel("●");
        lblNoLeidos.setFont(FONT_TITLE);
        lblNoLeidos.setForeground(NEON_GLOW);
        lblNoLeidos.setVisible(false);

        lblEstado = new JLabel(estadoInicial);
        lblEstado.setFont(FONT_SMALL);
        lblEstado.setForeground("En línea".equalsIgnoreCase(estadoInicial) ? SUCCESS_NEON : TEXT_MUTED);

        JPanel filaNombre = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        filaNombre.setBackground(BG_BURGUNDY);
        filaNombre.add(lblNombre);
        filaNombre.add(lblNoLeidos);

        infoUsuario.add(filaNombre);
        infoUsuario.add(Box.createVerticalStrut(2));
        infoUsuario.add(lblEstado);

        header.add(avatar, BorderLayout.WEST);
        header.add(infoUsuario, BorderLayout.CENTER);

        contenedorMensajes = new JPanel();
        contenedorMensajes.setLayout(new BoxLayout(contenedorMensajes, BoxLayout.Y_AXIS));
        contenedorMensajes.setBackground(BG_VOID);
        contenedorMensajes.setBorder(new EmptyBorder(8, 10, 8, 10));

        scrollMensajes = new JScrollPane(contenedorMensajes);
        scrollMensajes.setBorder(null);
        scrollMensajes.getViewport().setBackground(BG_VOID);
        scrollMensajes.getVerticalScrollBar().setUnitIncrement(16);

        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setBackground(BG_BURGUNDY);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, NEON_CRIMSON),
                new EmptyBorder(10, 14, 10, 14)
        ));

        txtMensaje = crearInputTexto("Escribe un mensaje...");
        btnEnviar = new JButton(new IconoAvionPapel(TEXT_PRIMARY, 18));
        btnEnviar.setToolTipText("Enviar mensaje");
        btnEnviar.setBackground(NEON_CRIMSON);
        btnEnviar.setBorder(new LineBorder(NEON_RED, 1, true));
        btnEnviar.setPreferredSize(new Dimension(46, 38));
        btnEnviar.setFocusPainted(false);
        btnEnviar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        Runnable enviarAccion = () -> {
            String msg = txtMensaje.getText().trim();
            if (!msg.isEmpty() && !msg.equals("Escribe un mensaje...")) {
                txtMensaje.setText("");
                if (onEnviar != null) {
                    onEnviar.accept(msg);
                }
            }
        };

        btnEnviar.addActionListener(e -> enviarAccion.run());
        txtMensaje.addActionListener(e -> enviarAccion.run());

        footer.add(txtMensaje, BorderLayout.CENTER);
        footer.add(btnEnviar, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
        add(scrollMensajes, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    public void setEstadoConexion(String estado) {
        lblEstado.setText(estado);
        lblEstado.setForeground("En línea".equalsIgnoreCase(estado) ? SUCCESS_NEON : TEXT_MUTED);
    }

    public void agregarMensaje(String autor, String texto, boolean propio) {
        JPanel fila = new JPanel(new FlowLayout(propio ? FlowLayout.RIGHT : FlowLayout.LEFT, 0, 0));
        fila.setBackground(BG_VOID);

        JPanel burbuja = new JPanel(new BorderLayout(0,2));
        burbuja.setLayout(new BoxLayout(burbuja, BoxLayout.Y_AXIS));
        burbuja.setBackground(propio ? new Color(0x4A, 0x0B, 0x1D) : BG_CARD);
        burbuja.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(propio ? NEON_RED : NEON_CRIMSON, 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));

        JLabel lblAutor = new JLabel(autor);
        lblAutor.setFont(FONT_SMALL);
        lblAutor.setForeground(propio ? NEON_GLOW : TEXT_MUTED);

        JLabel lblTexto = new JLabel("<html><body style='width: 320px;'>" + escaparHtml(texto) + "</body></html>");
        lblTexto.setFont(FONT_BODY);
        lblTexto.setForeground(TEXT_PRIMARY);


        burbuja.add(lblTexto);
        fila.add(burbuja);

        Dimension d = fila.getPreferredSize();
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, d.height));

        //Anhadimos un pequenho separador fijo entre los mensajes
        if (contenedorMensajes.getComponentCount() > 0) {
            JPanel separador = new JPanel();
            separador.setOpaque(false);
            separador.setAlignmentX(Component.LEFT_ALIGNMENT);
            separador.setPreferredSize(new Dimension(0, 10));
            separador.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
            contenedorMensajes.add(separador);
        }
        contenedorMensajes.add(fila);
        contenedorMensajes.revalidate();
        contenedorMensajes.repaint();

        SwingUtilities.invokeLater(() -> {
            JScrollBar bar = scrollMensajes.getVerticalScrollBar();
            bar.setValue(bar.getMaximum());
        });
    }

    public void enfocarInput() {
        txtMensaje.requestFocusInWindow();
    }

    public void setMensajesNoLeidos(boolean noLeidos) {
        lblNoLeidos.setVisible(noLeidos);
    }
}