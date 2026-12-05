package org.usc.mensaxeriap2p.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.function.BiConsumer;

import static org.usc.mensaxeriap2p.gui.TemaWhatTell.*;

public class PantallaRegistro extends JFrame {


    private final JTextField txtUsuario;
    private final JPasswordField txtPassword;
    private final JPasswordField txtRepitePassword;
    private final JButton btnRegistrarse;
    private final JButton btnVolverLogin;
    private final JLabel lblEstado;

    public PantallaRegistro(BiConsumer<String,String> onRegistrar, Runnable onVolverLogin) {
        super("WhatTell // REGISTRO");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 580);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(390, 520));

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG_VOID);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_BURGUNDY);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NEON_RED, 2, true),
                new EmptyBorder(26, 26, 26, 26)
        ));

        JLabel lblTitulo = new JLabel("Crear cuenta en WhatTell");
        lblTitulo.setFont(FONT_TITLE);
        lblTitulo.setForeground(TEXT_PRIMARY);
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblUser = crearEtiquetaCampo("NOMBRE DE USUARIO");
        txtUsuario = crearInputTexto("Elige tu nombre de usuario...");

        JLabel lblPass = crearEtiquetaCampo("CONTRASEÑA");
        txtPassword = crearInputPassword("Introduce tu contraseña...");

        JLabel lblRepite = crearEtiquetaCampo("REPITE CONTRASEÑA");
        txtRepitePassword = crearInputPassword("Repite tu contraseña...");

        btnRegistrarse = crearBotonNeon("Registrarse");
        btnRegistrarse.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRegistrarse.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        btnVolverLogin = crearBotonSecundario("← Volver al inicio de sesión");
        btnVolverLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVolverLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        lblEstado = new JLabel(" ");
        lblEstado.setFont(FONT_SMALL);
        lblEstado.setForeground(NEON_GLOW);
        lblEstado.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(lblTitulo);
        card.add(Box.createVerticalStrut(22));
        card.add(lblUser);
        card.add(Box.createVerticalStrut(6));
        card.add(txtUsuario);
        card.add(Box.createVerticalStrut(14));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(6));
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(14));
        card.add(lblRepite);
        card.add(Box.createVerticalStrut(6));
        card.add(txtRepitePassword);
        card.add(Box.createVerticalStrut(22));
        card.add(btnRegistrarse);
        card.add(Box.createVerticalStrut(10));
        card.add(lblEstado);
        card.add(Box.createVerticalStrut(8));
        card.add(btnVolverLogin);

        root.add(card);
        setContentPane(root);

        Runnable triggerRegistro = () -> {
            String user = txtUsuario.getText().trim();
            String pass = new String(txtPassword.getPassword());
            String repite = new String(txtRepitePassword.getPassword());

            if (user.isEmpty() || pass.isEmpty() || repite.isEmpty()) {
                setEstado("Rellena todos los campos.");
                return;
            }
            if (!pass.equals(repite)) {
                setEstado("Las contraseñas no coinciden.");
                return;
            }
            if (onRegistrar != null) {
                onRegistrar.accept(user, pass);
            }
        };

        btnRegistrarse.addActionListener(e -> triggerRegistro.run());
        txtRepitePassword.addActionListener(e -> triggerRegistro.run());

        btnVolverLogin.addActionListener(e -> {
            if (onVolverLogin != null) {
                onVolverLogin.run();
            }
        });
    }

    public void setEstado(String msg) {
        lblEstado.setText(msg);
    }

    public void limpiarCampos() {
        txtUsuario.setText("");
        txtPassword.setText("");
        txtRepitePassword.setText("");
        lblEstado.setText(" ");
    }
}