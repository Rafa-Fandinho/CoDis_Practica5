package org.usc.mensaxeriap2p.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.function.BiConsumer;

import static org.usc.mensaxeriap2p.gui.TemaWhatTell.*;

public class PantallaLogin extends JFrame {
    private final JTextField txtUsuario;
    private final JPasswordField txtPassword;
    private final JButton btnConectar;
    private final JLabel lblEstado;
    private final JButton btnIrRegistro;

    public PantallaLogin(BiConsumer<String, String> onConectar, Runnable onAbrirRegistro) {
        super("WhatTell // ACCESO");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 500);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(380, 480));

        JPanel root = new JPanel(new GridBagLayout()); //para centrar la tarjeta al margen de cambios de tamanho
        root.setBackground(BG_VOID);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_BURGUNDY);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NEON_RED, 2, true),
                new EmptyBorder(28, 26, 28, 26)
        ));


        JLabel lblTitulo = new JLabel("¡Bienvenid@ a WhatTell!");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(TEXT_PRIMARY);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblUser = crearEtiquetaCampo("NOMBRE DE USUARIO");
        txtUsuario = crearInputTexto("Introduce tu alias...");

        JLabel lblPass = crearEtiquetaCampo("CONTRASEÑA");
        txtPassword = crearInputPassword("Introduce tu clave...");

        btnConectar = crearBotonNeon("Conectarse");
        btnConectar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnConectar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        //Para avisos relativos a los campos de input
        lblEstado = new JLabel(" ");
        lblEstado.setFont(FONT_SMALL);
        lblEstado.setForeground(NEON_GLOW);
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Bloque inferior: "¿Aún no tienes una cuenta? Regístrate"
        JPanel filaRegistro = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        filaRegistro.setBackground(BG_BURGUNDY);
        filaRegistro.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSinCuenta = new JLabel("¿Aún no tienes una cuenta?");
        lblSinCuenta.setFont(FONT_SMALL);
        lblSinCuenta.setForeground(TEXT_MUTED);

        btnIrRegistro = new JButton("Regístrate");
        btnIrRegistro.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnIrRegistro.setForeground(NEON_GLOW);
        btnIrRegistro.setBackground(BG_BURGUNDY);
        btnIrRegistro.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        btnIrRegistro.setContentAreaFilled(false);
        btnIrRegistro.setFocusPainted(false);
        btnIrRegistro.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        filaRegistro.add(lblSinCuenta);
        filaRegistro.add(btnIrRegistro);

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(26)); //separador
        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUsuario);
        card.add(Box.createVerticalStrut(16));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(24));
        card.add(btnConectar);
        card.add(Box.createVerticalStrut(12));
        card.add(lblEstado);
        card.add(Box.createVerticalStrut(8));
        card.add(filaRegistro);

        root.add(card);
        setContentPane(root);

        //Disparador para conectarse, se activa al pulsar el boton conectarse o tras enter en contrasenha
        Runnable triggerLogin = () -> {
            String user = txtUsuario.getText().trim();
            String pass = new String(txtPassword.getPassword());
            if (user.isEmpty() || pass.isEmpty()) {
                setEstado("Completa usuario y contraseña.");
                return;
            }
            if (onConectar != null) {
                onConectar.accept(user, pass);
            }
        };

        btnConectar.addActionListener(e -> triggerLogin.run());
        txtPassword.addActionListener(e -> triggerLogin.run());
        btnIrRegistro.addActionListener(e -> {
            if (onAbrirRegistro != null) {
                onAbrirRegistro.run();
            }
        });
    }

    public void setEstado(String msg) {
        lblEstado.setText(msg);
    }

    public void limpiarCampos() {
        txtPassword.setText("");
        lblEstado.setText(" ");
    }
}