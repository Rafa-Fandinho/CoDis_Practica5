package org.usc.mensaxeriap2p.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.*;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.usc.mensaxeriap2p.gui.TemaWhatTell.*;

public class PantallaPrincipal extends JFrame {

    public static class SolicitudAmistadUI {
        public final String remitente;
        public final String id;

        public SolicitudAmistadUI(String remitente, String id) {
            this.remitente = remitente;
            this.id = id;
        }
    }

    private String usuarioActual;

    private final DefaultListModel<String> modeloAmigosOnline = new DefaultListModel<>();
    private final JList<String> listaAmigosOnline;
    private final Set<String> chatsNoLeidos = new HashSet<>();
    private String chatAbierto = null;

    private final Map<String, PanelChat> panelesChatPorUsuario = new LinkedHashMap<>();
    private final Set<String> solicitudesEnviadas = new HashSet<>();

    private final CardLayout cardDerechaLayout = new CardLayout();
    private final JPanel contenedorDerecha;
    private final JPanel panelBienvenidaDerecha;
    private final PanelPerfil panelPerfil;
    private final PanelSolicitudes panelSolicitudes;
    private final PanelCambiarClave panelCambiarClave;

    private final JTextField txtBuscarAmigo;
    private final JPanel panelResultadoBusqueda;
    private final JButton btnMenuPuntos;
    private final JPopupMenu menuOpciones;
    private final JMenuItem itemSolicitudes;

    private BiConsumer<String, String> onEnviarMensajeP2P;
    private Consumer<String> onSolicitarAmistad;
    private BiConsumer<String, String> onResponderSolicitud;
    private Consumer<String> onCambiarNombreUsuario;
    private BiConsumer<String,String> onCambiarClave;
    private Runnable onCerrarSesion;
    private Function<String, List<String>> onBuscarUsuarios;

    public PantallaPrincipal(String usuarioActual) {
        super("WhatTell // " + usuarioActual);
        this.usuarioActual = usuarioActual;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1020, 680);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(820, 540));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_VOID);

        // ---------------- COLUMNA IZQUIERDA ----------------
        JPanel panelIzquierdo = new JPanel(new BorderLayout());
        panelIzquierdo.setPreferredSize(new Dimension(320, 0));
        panelIzquierdo.setBackground(BG_BURGUNDY);
        panelIzquierdo.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, NEON_RED));

        JPanel barraSuperiorIzq = new JPanel(new BorderLayout(8, 0));
        barraSuperiorIzq.setBackground(BG_BURGUNDY);
        barraSuperiorIzq.setBorder(new EmptyBorder(12, 12, 8, 12));

        btnMenuPuntos = crearBotonTresPuntos();
        menuOpciones = new JPopupMenu();
        menuOpciones.setBackground(BG_CARD);
        menuOpciones.setBorder(new LineBorder(NEON_RED, 1));

        JMenuItem itemPerfil = crearItemMenu("perfil");
        itemSolicitudes = crearItemMenu("solicitudes recibidas");
        menuOpciones.add(itemPerfil);
        menuOpciones.add(itemSolicitudes);

        btnMenuPuntos.addActionListener(e ->
                menuOpciones.show(btnMenuPuntos, 0, btnMenuPuntos.getHeight())
        );

        JPanel cajaBusqueda = new JPanel(new BorderLayout(6, 0));
        cajaBusqueda.setBackground(BG_CARD);
        cajaBusqueda.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(NEON_CRIMSON, 1, true),
                new EmptyBorder(6, 8, 6, 8)
        ));
        cajaBusqueda.add(new JLabel(new IconoLupa(NEON_GLOW, 15)), BorderLayout.WEST);

        txtBuscarAmigo = new JTextField();
        txtBuscarAmigo.setBackground(BG_CARD);
        txtBuscarAmigo.setForeground(TEXT_PRIMARY);
        txtBuscarAmigo.setCaretColor(NEON_RED);
        txtBuscarAmigo.setFont(FONT_BODY);
        txtBuscarAmigo.setBorder(null);
        aplicarPlaceholder(txtBuscarAmigo, "Busca a tu nuevo amigo!");

        cajaBusqueda.add(txtBuscarAmigo, BorderLayout.CENTER);

        barraSuperiorIzq.add(btnMenuPuntos, BorderLayout.WEST);
        barraSuperiorIzq.add(cajaBusqueda, BorderLayout.CENTER);

        panelResultadoBusqueda = new JPanel(new BorderLayout());
        panelResultadoBusqueda.setBackground(BG_PANEL);
        panelResultadoBusqueda.setVisible(false);

        JPanel seccionChats = new JPanel(new BorderLayout());
        seccionChats.setBackground(BG_BURGUNDY);

        JLabel lblChatsHeader = new JLabel("  AMIGOS EN LÍNEA");
        lblChatsHeader.setFont(FONT_SMALL);
        lblChatsHeader.setForeground(NEON_GLOW);
        lblChatsHeader.setBorder(new EmptyBorder(8, 10, 6, 10));

        listaAmigosOnline = new JList<>(modeloAmigosOnline);
        listaAmigosOnline.setBackground(BG_BURGUNDY);
        listaAmigosOnline.setForeground(TEXT_PRIMARY);
        listaAmigosOnline.setSelectionBackground(BG_CARD);
        listaAmigosOnline.setSelectionForeground(NEON_GLOW);
        listaAmigosOnline.setFixedCellHeight(56);
        listaAmigosOnline.setCellRenderer(new RendererAmigoOnline());

        JScrollPane scrollChats = new JScrollPane(listaAmigosOnline);
        scrollChats.setBorder(null);
        scrollChats.getViewport().setBackground(BG_BURGUNDY);

        seccionChats.add(lblChatsHeader, BorderLayout.NORTH);
        seccionChats.add(scrollChats, BorderLayout.CENTER);

        JPanel centroIzq = new JPanel(new BorderLayout());
        centroIzq.setBackground(BG_BURGUNDY);
        centroIzq.add(panelResultadoBusqueda, BorderLayout.NORTH);
        centroIzq.add(seccionChats, BorderLayout.CENTER);

        panelIzquierdo.add(barraSuperiorIzq, BorderLayout.NORTH);
        panelIzquierdo.add(centroIzq, BorderLayout.CENTER);

        // ---------------- PANEL DERECHO ----------------
        contenedorDerecha = new JPanel(cardDerechaLayout);
        contenedorDerecha.setBackground(BG_VOID);

        panelBienvenidaDerecha = crearPanelBienvenida();
        panelPerfil = new PanelPerfil(
                this.usuarioActual,
                nuevoNombre -> {
                    if (onCambiarNombreUsuario != null) {
                        onCambiarNombreUsuario.accept(nuevoNombre);
                    }
                    this.usuarioActual = nuevoNombre;
                    setTitle("WhatTell // " + nuevoNombre);
                },
                () -> cardDerechaLayout.show(contenedorDerecha, "CAMBIAR_CLAVE"),
                () -> cardDerechaLayout.show(contenedorDerecha, "BIENVENIDA")
        );

        panelSolicitudes = new PanelSolicitudes(
                (remitente, decision) -> {
                    if (onResponderSolicitud != null) {
                        onResponderSolicitud.accept(remitente, decision);
                    }
                },
                () -> cardDerechaLayout.show(contenedorDerecha, "BIENVENIDA")
        );

        panelCambiarClave = new PanelCambiarClave(
                (anterior, nueva) -> {
                    if (onCambiarClave != null) {
                        onCambiarClave.accept(anterior,nueva);
                    }
                },
                () -> cardDerechaLayout.show(contenedorDerecha, "PERFIL")
        );


        contenedorDerecha.add(panelBienvenidaDerecha, "BIENVENIDA");
        contenedorDerecha.add(panelPerfil, "PERFIL");
        contenedorDerecha.add(panelCambiarClave, "CAMBIAR_CLAVE");
        contenedorDerecha.add(panelSolicitudes, "SOLICITUDES");

        mainPanel.add(panelIzquierdo, BorderLayout.WEST);
        mainPanel.add(contenedorDerecha, BorderLayout.CENTER);
        setContentPane(mainPanel);

        // ---------------- EVENTOS ----------------
        itemPerfil.addActionListener(e -> {
            chatAbierto = null;
            listaAmigosOnline.clearSelection();
            panelPerfil.setNombreActual(this.usuarioActual);
            cardDerechaLayout.show(contenedorDerecha, "PERFIL");
        });

        itemSolicitudes.addActionListener(e -> {
                    listaAmigosOnline.clearSelection();
                    chatAbierto = null;
                    cardDerechaLayout.show(contenedorDerecha, "SOLICITUDES");
                }
        );

        listaAmigosOnline.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                String seleccionado = listaAmigosOnline.getSelectedValue();
                if (seleccionado != null) {
                    abrirChatCon(seleccionado);
                }
            }
        });

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (onCerrarSesion != null) {
                    onCerrarSesion.run();
                } else {
                    dispose();
                    System.exit(0);
                }
            }
        });

        txtBuscarAmigo.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { actualizarBusqueda(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarBusqueda(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarBusqueda(); }
        });
    }

    //Setters de callbacks (enchufes de eventos)
    public void setOnEnviarMensajeP2P(BiConsumer<String, String> cb) { this.onEnviarMensajeP2P = cb; }
    public void setOnSolicitarAmistad(Consumer<String> cb) { this.onSolicitarAmistad = cb; }
    public void setOnResponderSolicitud(BiConsumer<String, String> cb) { this.onResponderSolicitud = cb; }
    public void setOnCambiarNombreUsuario(Consumer<String> cb) { this.onCambiarNombreUsuario = cb; }
    public void setOnCambiarClaveAcceso(BiConsumer<String,String> cb) { this.onCambiarClave = cb; }
    public void setOnCerrarSesion(Runnable cb) {this.onCerrarSesion = cb;}
    public void setOnBuscarUsuarios(Function<String, List<String>> cb) {this.onBuscarUsuarios = cb;}

    public void establecerAmigosEnLinea(Collection<String> amigosOnline) {
        SwingUtilities.invokeLater(() -> {
            String previoSeleccionado = listaAmigosOnline.getSelectedValue();
            modeloAmigosOnline.clear();
            List<String> ordenados = new ArrayList<>(amigosOnline);
            Collections.sort(ordenados);
            for (String amigo : ordenados) {
                if (!amigo.equals(usuarioActual)) {
                    modeloAmigosOnline.addElement(amigo);
                    asegurarPanelChat(amigo);
                }
            }
            if (previoSeleccionado != null && modeloAmigosOnline.contains(previoSeleccionado)) {
                listaAmigosOnline.setSelectedValue(previoSeleccionado, true);
            }
            for (Map.Entry<String, PanelChat> entry : panelesChatPorUsuario.entrySet()) {
                boolean online = ordenados.contains(entry.getKey());
                entry.getValue().setEstadoConexion(online ? "En línea" : "Desconectado");
            }
        });
    }

    public void abrirChatCon(String amigo) {
        SwingUtilities.invokeLater(() -> {
            chatAbierto = amigo;
            chatsNoLeidos.remove(amigo);
            listaAmigosOnline.repaint();
            PanelChat chat = asegurarPanelChat(amigo);
            cardDerechaLayout.show(contenedorDerecha, "CHAT_" + amigo);
            chat.enfocarInput();
        });
    }

    public void recibirMensajeP2P(String remitente, String contenido) {
        SwingUtilities.invokeLater(() -> {
            PanelChat chat = asegurarPanelChat(remitente);
            chat.agregarMensaje(remitente, contenido, false);
            if(!remitente.equals(chatAbierto)){
                chatsNoLeidos.add(remitente);
                listaAmigosOnline.repaint();
            }
        });
    }

    public void marcarSolicitudEnRevision(String usuarioDestino) {
        SwingUtilities.invokeLater(() -> {
            solicitudesEnviadas.add(usuarioDestino);
            actualizarBusqueda();
        });
    }

    public void establecerSolicitudesRecibidas(List<SolicitudAmistadUI> solicitudes) {
        SwingUtilities.invokeLater(() -> {
            panelSolicitudes.setSolicitudes(solicitudes);
            itemSolicitudes.setText(
                    solicitudes.isEmpty()
                            ? "solicitudes recibidas"
                            : "solicitudes recibidas (" + solicitudes.size() + ")"
            );
        });
    }

    private PanelChat asegurarPanelChat(String amigo) {
        return panelesChatPorUsuario.computeIfAbsent(amigo, nombre -> {
            PanelChat pc = new PanelChat(nombre, "En línea", texto -> pcAgregarYEnviar(nombre, texto));
            contenedorDerecha.add(pc, "CHAT_" + nombre);
            return pc;
        });
    }

    private void pcAgregarYEnviar(String destinatario, String texto) {
        PanelChat chat = asegurarPanelChat(destinatario);
        chat.agregarMensaje(usuarioActual, texto, true);
        if (onEnviarMensajeP2P != null) {
            onEnviarMensajeP2P.accept(destinatario, texto);
        }
    }

    public void mostrarCandidatosBusqueda(List<String> candidatos) {
        SwingUtilities.invokeLater(() -> {
            String filtroActual = txtBuscarAmigo.getText().trim();
            if (filtroActual.isEmpty() || filtroActual.equals("Busca a tu nuevo amigo!")) {
                panelResultadoBusqueda.setVisible(false);
                panelResultadoBusqueda.removeAll();
                revalidate();
                repaint();
                return;
            }

            panelResultadoBusqueda.removeAll();
            if (candidatos == null || candidatos.isEmpty()) {
                panelResultadoBusqueda.setVisible(false);
                revalidate();
                repaint();
                return;
            }

            JPanel listaCandidatos = new JPanel();
            listaCandidatos.setLayout(new BoxLayout(listaCandidatos, BoxLayout.Y_AXIS));
            listaCandidatos.setBackground(BG_PANEL);

            for (String candidato : candidatos) {
                if (candidato == null || candidato.isBlank() || candidato.equalsIgnoreCase(usuarioActual)) {
                    continue;
                }

                JPanel tarjeta = new JPanel(new BorderLayout(8, 0));
                tarjeta.setBackground(BG_CARD);
                tarjeta.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(NEON_RED, 1, true),
                        new EmptyBorder(8, 10, 8, 10)
                ));
                tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

                JPanel info = new JPanel(new GridLayout(2, 1));
                info.setBackground(BG_CARD);
                JLabel lblNombre = new JLabel(candidato);
                lblNombre.setFont(FONT_BOLD);
                lblNombre.setForeground(TEXT_PRIMARY);
                JLabel lblSub = new JLabel("CANDIDATO");
                lblSub.setFont(FONT_SMALL);
                lblSub.setForeground(TEXT_MUTED);
                info.add(lblNombre);
                info.add(lblSub);

                boolean yaEnviada = solicitudesEnviadas.contains(candidato);
                JButton btnSolicitar = new JButton(yaEnviada ? "En revision" : "Solicitar amistad");
                btnSolicitar.setFont(FONT_SMALL);
                btnSolicitar.setFocusPainted(false);
                btnSolicitar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

                if (yaEnviada) {
                    btnSolicitar.setEnabled(false);
                    btnSolicitar.setBackground(new Color(0x3B, 0x16, 0x20));
                    btnSolicitar.setForeground(TEXT_MUTED);
                    btnSolicitar.setBorder(new LineBorder(TEXT_MUTED, 1, true));
                } else {
                    btnSolicitar.setEnabled(true);
                    btnSolicitar.setBackground(NEON_CRIMSON);
                    btnSolicitar.setForeground(TEXT_PRIMARY);
                    btnSolicitar.setBorder(new LineBorder(NEON_RED, 1, true));
                    btnSolicitar.addActionListener(e -> {
                        solicitudesEnviadas.add(candidato);
                        btnSolicitar.setText("En revision");
                        btnSolicitar.setEnabled(false);
                        btnSolicitar.setBackground(new Color(0x3B, 0x16, 0x20));
                        btnSolicitar.setForeground(TEXT_MUTED);
                        btnSolicitar.setBorder(new LineBorder(TEXT_MUTED, 1, true));
                        if (onSolicitarAmistad != null) {
                            onSolicitarAmistad.accept(candidato);
                        }
                    });
                }

                tarjeta.add(new JLabel(new IconoAvatar(NEON_RED, 30)), BorderLayout.WEST);
                tarjeta.add(info, BorderLayout.CENTER);
                tarjeta.add(btnSolicitar, BorderLayout.EAST);

                listaCandidatos.add(tarjeta);
                listaCandidatos.add(Box.createVerticalStrut(4));
            }

            if (listaCandidatos.getComponentCount() == 0) {
                panelResultadoBusqueda.setVisible(false);
            } else {
                panelResultadoBusqueda.setBorder(new EmptyBorder(4, 12, 8, 12));
                panelResultadoBusqueda.add(listaCandidatos, BorderLayout.CENTER);
                panelResultadoBusqueda.setVisible(true);
            }
            revalidate();
            repaint();
        });
    }

    private void actualizarBusqueda() {
        String texto = txtBuscarAmigo.getText().trim();
        if (texto.isEmpty() || texto.equals("Busca a tu nuevo amigo!")) {
            panelResultadoBusqueda.setVisible(false);
            panelResultadoBusqueda.removeAll();
            revalidate();
            repaint();
            return;
        }

        if (onBuscarUsuarios != null) {
            List<String> encontrados = onBuscarUsuarios.apply(texto);
            if (encontrados != null) {
                mostrarCandidatosBusqueda(encontrados);
            }
        }
    }

    private JPanel crearPanelBienvenida() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(BG_VOID);
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(BG_VOID);

        JLabel l1 = new JLabel("WHATTELL // CANAL DIRECTO");
        l1.setFont(FONT_SUBTITLE);
        l1.setForeground(NEON_RED);
        l1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel l2 = new JLabel("Selecciona un amigo en línea para iniciar un chat.");
        l2.setFont(FONT_BODY);
        l2.setForeground(TEXT_MUTED);
        l2.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(l1);
        box.add(Box.createVerticalStrut(6));
        box.add(l2);
        p.add(box);
        return p;
    }

    // ==================== SUBPANELES Y RENDERER ====================
    private static class PanelPerfil extends JPanel {
        private final JTextField txtNuevoNombre;

        PanelPerfil(String nombreActual,
                    Consumer<String> onGuardarNombre,
                    Runnable onCambiarClave,
                    Runnable onVolver) {
            super(new GridBagLayout());
            setBackground(BG_VOID);

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(BG_BURGUNDY);
            card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(NEON_RED, 2, true),
                    new EmptyBorder(24, 28, 24, 28)
            ));
            card.setPreferredSize(new Dimension(420, 310));

            JLabel lblTitulo = new JLabel("PERFIL DE USUARIO");
            lblTitulo.setFont(FONT_TITLE);
            lblTitulo.setForeground(TEXT_PRIMARY);
            lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblCampo = crearEtiquetaCampo("MODIFICAR NOMBRE DE USUARIO");
            lblCampo.setAlignmentX(Component.LEFT_ALIGNMENT);

            txtNuevoNombre = crearInputTexto("Nuevo nombre de usuario");
            txtNuevoNombre.setText(nombreActual);
            txtNuevoNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtNuevoNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            JButton btnGuardarNombre = crearBotonNeon("Guardar nombre");
            btnGuardarNombre.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnGuardarNombre.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            JButton btnCambiarClave = crearBotonSecundario("cambiar clave de acceso");
            btnCambiarClave.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnCambiarClave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            JButton btnVolver = crearBotonSecundario("← Volver al chat");
            btnVolver.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnVolver.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

            btnGuardarNombre.addActionListener(e -> {
                String val = txtNuevoNombre.getText().trim();
                if (!val.isEmpty() && onGuardarNombre != null) {
                    onGuardarNombre.accept(val);
                    JOptionPane.showMessageDialog(this, "Nombre actualizado a: " + val);
                }
            });

            btnCambiarClave.addActionListener(e -> {
                if (onCambiarClave != null) onCambiarClave.run();
            });

            btnVolver.addActionListener(e -> {
                if (onVolver != null) onVolver.run();
            });

            card.add(lblTitulo);
            card.add(Box.createVerticalStrut(18));
            card.add(lblCampo);
            card.add(Box.createVerticalStrut(6));
            card.add(txtNuevoNombre);
            card.add(Box.createVerticalStrut(12));
            card.add(btnGuardarNombre);
            card.add(Box.createVerticalStrut(14));
            card.add(btnCambiarClave);
            card.add(Box.createVerticalStrut(12));
            card.add(btnVolver);

            add(card);
        }

        void setNombreActual(String nombre) {
            txtNuevoNombre.setText(nombre);
        }
    }

    private static class PanelSolicitudes extends JPanel {
        private final JPanel listaTarjetas;
        private final BiConsumer<String, String> onDecision;

        PanelSolicitudes(BiConsumer<String, String> onDecision, Runnable onVolver) {
            super(new BorderLayout());
            this.onDecision = onDecision;
            setBackground(BG_VOID);

            JPanel top = new JPanel(new BorderLayout());
            top.setBackground(BG_BURGUNDY);
            top.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, NEON_RED),
                    new EmptyBorder(12, 18, 12, 18)
            ));

            JLabel titulo = new JLabel("solicitudes de amistad");
            titulo.setFont(FONT_TITLE);
            titulo.setForeground(TEXT_PRIMARY);

            JButton btnVolver = crearBotonSecundario("← Volver");
            btnVolver.addActionListener(e -> {
                if (onVolver != null) onVolver.run();
            });

            top.add(titulo, BorderLayout.WEST);
            top.add(btnVolver, BorderLayout.EAST);

            listaTarjetas = new JPanel();
            listaTarjetas.setLayout(new BoxLayout(listaTarjetas, BoxLayout.Y_AXIS));
            listaTarjetas.setBackground(BG_VOID);
            listaTarjetas.setBorder(new EmptyBorder(16, 18, 16, 18));

            JScrollPane scroll = new JScrollPane(listaTarjetas);
            scroll.setBorder(null);
            scroll.getViewport().setBackground(BG_VOID);

            add(top, BorderLayout.NORTH);
            add(scroll, BorderLayout.CENTER);
        }

        void setSolicitudes(List<SolicitudAmistadUI> solicitudes) {
            listaTarjetas.removeAll();
            if (solicitudes == null || solicitudes.isEmpty()) {
                JLabel vacio = new JLabel("No tienes solicitudes pendientes.");
                vacio.setFont(FONT_BODY);
                vacio.setForeground(TEXT_MUTED);
                listaTarjetas.add(vacio);
            } else {
                for (SolicitudAmistadUI sol : solicitudes) {
                    listaTarjetas.add(crearTarjetaSolicitud(sol));
                    listaTarjetas.add(Box.createVerticalStrut(10));
                }
            }
            listaTarjetas.revalidate();
            listaTarjetas.repaint();
        }

        private JPanel crearTarjetaSolicitud(SolicitudAmistadUI sol) {
            JPanel card = new JPanel(new BorderLayout(12, 0));
            card.setBackground(BG_CARD);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
            card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(NEON_RED, 1, true),
                    new EmptyBorder(10, 14, 10, 14)
            ));

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setBackground(BG_CARD);

            JLabel lblUser = new JLabel(sol.remitente);
            lblUser.setFont(FONT_BOLD);
            lblUser.setForeground(TEXT_PRIMARY);



            info.add(lblUser);

            JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            acciones.setBackground(BG_CARD);

            JButton btnAceptar = new JButton("✓");
            btnAceptar.setFont(FONT_BOLD);
            btnAceptar.setForeground(BG_VOID);
            btnAceptar.setBackground(SUCCESS_NEON);
            btnAceptar.setFocusPainted(false);
            btnAceptar.setPreferredSize(new Dimension(46, 40));
            btnAceptar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JButton btnCancelar = new JButton("x");
            btnCancelar.setFont(FONT_BOLD);
            btnCancelar.setForeground(TEXT_PRIMARY);
            btnCancelar.setBackground(NEON_CRIMSON);
            btnCancelar.setFocusPainted(false);
            btnCancelar.setPreferredSize(new Dimension(46, 40));
            btnCancelar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            btnAceptar.addActionListener(e -> {
                if (onDecision != null) onDecision.accept(sol.remitente, "ACEPTAR");
                listaTarjetas.remove(card);
                listaTarjetas.revalidate();
                listaTarjetas.repaint();
            });

            btnCancelar.addActionListener(e -> {
                if (onDecision != null) onDecision.accept(sol.remitente, "RECHAZAR");
                listaTarjetas.remove(card);
                listaTarjetas.revalidate();
                listaTarjetas.repaint();
            });

            acciones.add(btnAceptar);
            acciones.add(btnCancelar);

            card.add(new JLabel(new IconoAvatar(NEON_GLOW, 36)), BorderLayout.WEST);
            card.add(info, BorderLayout.CENTER);
            card.add(acciones, BorderLayout.EAST);
            return card;
        }
    }

    private class RendererAmigoOnline extends JPanel implements ListCellRenderer<String> {
        private final JLabel lblAvatar = new JLabel();
        private final JLabel lblNombre = new JLabel();
        private final JLabel lblEstado = new JLabel("● En línea");

        RendererAmigoOnline() {
            setLayout(new BorderLayout(10, 0));
            setOpaque(true);
            setBorder(new EmptyBorder(6, 12, 6, 12));

            lblNombre.setFont(FONT_BOLD);
            lblEstado.setFont(FONT_SMALL);
            lblEstado.setForeground(SUCCESS_NEON);

            JPanel textos = new JPanel();
            textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
            textos.setOpaque(false);
            textos.add(lblNombre);
            textos.add(lblEstado);

            add(lblAvatar, BorderLayout.WEST);
            add(textos, BorderLayout.CENTER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends String> list,
                                                      String value,
                                                      int index,
                                                      boolean isSelected,
                                                      boolean cellHasFocus) {
            boolean noLeidos = chatsNoLeidos.contains(value);

            lblNombre.setText(noLeidos ? value + "  ●" : value);
            lblNombre.setFont(noLeidos ? FONT_BOLD : FONT_BODY);
            lblAvatar.setIcon(new IconoAvatar(isSelected ? NEON_GLOW : NEON_RED, 34));

            if (isSelected) {
                setBackground(BG_CARD);
                lblNombre.setForeground(NEON_GLOW);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 3, 0, 0, NEON_RED),
                        new EmptyBorder(6, 9, 6, 12)
                ));
            } else {
                setBackground(BG_BURGUNDY);
                lblNombre.setForeground(TEXT_PRIMARY);
                setBorder(new EmptyBorder(6, 12, 6, 12));
            }
            return this;
        }
    }

    private static class PanelCambiarClave extends JPanel {
        private final JPasswordField txtAnterior;
        private final JPasswordField txtNueva;
        private final JPasswordField txtRepiteNueva;
        private final JLabel lblEstado;

        PanelCambiarClave(BiConsumer<String,String> onCambiar, Runnable onVolver) {
            super(new GridBagLayout());
            setBackground(BG_VOID);

            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(BG_BURGUNDY);
            card.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(NEON_RED, 2, true),
                    new EmptyBorder(24, 28, 24, 28)
            ));
            card.setPreferredSize(new Dimension(430, 410));

            JLabel lblTitulo = new JLabel("CAMBIAR CLAVE DE ACCESO");
            lblTitulo.setFont(FONT_SUBTITLE);
            lblTitulo.setForeground(TEXT_PRIMARY);
            lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblAnt = crearEtiquetaCampo("CLAVE DE ACCESO ANTERIOR");
            lblAnt.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtAnterior = crearInputPassword("Clave actual...");
            txtAnterior.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtAnterior.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

            JLabel lblNva = crearEtiquetaCampo("CLAVE DE ACCESO NUEVA");
            lblNva.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtNueva = crearInputPassword("Nueva clave...");
            txtNueva.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtNueva.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

            JLabel lblRep = crearEtiquetaCampo("REPITE CLAVE DE ACCESO NUEVA");
            lblRep.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtRepiteNueva = crearInputPassword("Repite la nueva clave...");
            txtRepiteNueva.setAlignmentX(Component.LEFT_ALIGNMENT);
            txtRepiteNueva.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

            lblEstado = new JLabel(" ");
            lblEstado.setFont(FONT_SMALL);
            lblEstado.setForeground(NEON_GLOW);
            lblEstado.setAlignmentX(Component.LEFT_ALIGNMENT);

            JButton btnCambiar = crearBotonNeon("Cambiar");
            btnCambiar.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnCambiar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            JButton btnVolver = crearBotonSecundario("← Volver a perfil");
            btnVolver.setAlignmentX(Component.LEFT_ALIGNMENT);
            btnVolver.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

            btnCambiar.addActionListener(e -> {
                String ant = new String(txtAnterior.getPassword());
                String nva = new String(txtNueva.getPassword());
                String rep = new String(txtRepiteNueva.getPassword());

                if (ant.isEmpty() || nva.isEmpty() || rep.isEmpty()) {
                    lblEstado.setText("Completa los tres campos.");
                    return;
                }
                if (!nva.equals(rep)) {
                    lblEstado.setText("La nueva clave y su repetición no coinciden.");
                    return;
                }
                lblEstado.setText(" ");
                if (onCambiar != null) {
                    onCambiar.accept(ant, nva);
                }
            });

            btnVolver.addActionListener(e -> {
                lblEstado.setText(" ");
                if (onVolver != null) {
                    onVolver.run();
                }
            });

            card.add(lblTitulo);
            card.add(Box.createVerticalStrut(16));
            card.add(lblAnt);
            card.add(Box.createVerticalStrut(4));
            card.add(txtAnterior);
            card.add(Box.createVerticalStrut(12));
            card.add(lblNva);
            card.add(Box.createVerticalStrut(4));
            card.add(txtNueva);
            card.add(Box.createVerticalStrut(12));
            card.add(lblRep);
            card.add(Box.createVerticalStrut(4));
            card.add(txtRepiteNueva);
            card.add(Box.createVerticalStrut(10));
            card.add(lblEstado);
            card.add(Box.createVerticalStrut(10));
            card.add(btnCambiar);
            card.add(Box.createVerticalStrut(10));
            card.add(btnVolver);

            add(card);
        }
    }
}