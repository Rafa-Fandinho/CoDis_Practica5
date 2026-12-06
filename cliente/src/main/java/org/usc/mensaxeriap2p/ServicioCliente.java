package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.gui.PantallaLogin;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.gui.PantallaPrincipal;
import org.usc.mensaxeriap2p.gui.PantallaRegistro;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

//Interactua con el servidor y se coordina con la GUI
public class ServicioCliente {
    private final RemotaServidor servidor;
    private PantallaLogin vistaLogin;
    private PantallaRegistro vistaRegistro;
    private PantallaPrincipal vistaPrincipal;
    private String usuarioActual;
    static List<InfoUsuario> infoUsuarios = new ArrayList<>();

    public ServicioCliente(RemotaServidor servidor) {
        this.servidor = servidor;
    }

    public void mostrarLogin() {
        SwingUtilities.invokeLater(() -> {
            if (vistaRegistro != null) {
                vistaRegistro.dispose();
            }
            vistaLogin = new PantallaLogin(
                    this::login,
                    this::mostrarRegistro
            );
            vistaLogin.setVisible(true);
        });
    }

    public void mostrarRegistro() {
        SwingUtilities.invokeLater(() -> {
            if (vistaLogin != null) {
                vistaLogin.dispose();
            }
            vistaRegistro = new PantallaRegistro(
                    this::registro,
                    this::mostrarLogin
            );
            vistaRegistro.setVisible(true);
        });
    }

    private void login(String usuario, String password) {
        try {
            // Sustituye por el método real de login de tu RemotaServidor
            boolean ok = servidor.login(usuario, password);
            if (!ok) {
                SwingUtilities.invokeLater(() -> {
                    if (vistaLogin != null) {
                        vistaLogin.setEstado("Credenciales no válidas.");
                    }
                });
                return;
            }

            this.usuarioActual = usuario;
            SwingUtilities.invokeLater(() -> {
                if (vistaLogin != null) {
                    vistaLogin.dispose();
                }
                abrirPantallaPrincipal();
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                if (vistaLogin != null) {
                    vistaLogin.setEstado("Error de conexión: " + e.getMessage());
                }
            });
        }
    }

    private void registro(String usuario, String password) {
        try {
            // Sustituye por el método real de registro de tu RemotaServidor
            boolean registrado = servidor.rexistrar(usuario, password);
            if (!registrado) {
                SwingUtilities.invokeLater(() -> {
                    if (vistaRegistro != null) {
                        vistaRegistro.setEstado("No se pudo completar el registro.");
                    }
                });
                return;
            }

            SwingUtilities.invokeLater(() -> {
                if (vistaRegistro != null) {
                    vistaRegistro.dispose();
                }
                mostrarLogin();
                if (vistaLogin != null) {
                    vistaLogin.setEstado("Cuenta creada. Ya puedes conectarte.");
                }
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                if (vistaRegistro != null) {
                    vistaRegistro.setEstado("Error al registrar: " + e.getMessage());
                }
            });
        }
    }

    private void abrirPantallaPrincipal() {
        vistaPrincipal = new PantallaPrincipal(usuarioActual);

        vistaPrincipal.setOnEnviarMensajeP2P(this::enviarMensajeP2P);
        vistaPrincipal.setOnSolicitarAmistad(this::solicitarAmistad);
        vistaPrincipal.setOnResponderSolicitud(this::responderSolicitud);
        vistaPrincipal.setOnCambiarNombreUsuario(this::cambiarNombreUsuario);
        vistaPrincipal.setOnCambiarClaveAcceso(this::cambiarClaveAcceso);

        vistaPrincipal.setVisible(true);

        // Aquí cargaremos después la lista inicial de amigos y solicitudes pendientes
    }

    private void enviarMensajeP2P(String destinatario, String texto) {
        try {
            // Aquí irán los stubs P2P (RemotaPeer) de amigos conectados;
            // por ahora dejamos el punto claro sin cifrado.
            System.out.println("Enviando a " + destinatario + ": " + texto);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void solicitarAmistad(String usuarioDestino) {
        try {
            // Adapta al nombre de método de tu RemotaServidor
            servidor.solicitarAmizade(usuarioActual, usuarioDestino);
            vistaPrincipal.marcarSolicitudEnRevision(usuarioDestino);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void responderSolicitud(String remitente, String decision) {
        try {
            // Adapta al nombre de método de tu RemotaServidor ("ACEPTAR" / "RECHAZAR")
            servidor.responderSolicitudAmistad(usuarioActual, remitente, decision);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cambiarNombreUsuario(String nuevoNombre) {
        try {
            // Adapta al nombre de método de tu RemotaServidor
            servidor.actualizarNombreUsuario(usuarioActual, nuevoNombre);
            this.usuarioActual = nuevoNombre;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cambiarClaveAcceso(String claveAnterior, String claveNueva) {
        try {
            // Adapta al nombre de método de tu RemotaServidor
            servidor.cambiarClave(usuarioActual, claveAnterior, claveNueva);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<InfoUsuario> getInfoUsuarios() {
        return infoUsuarios;
    }

    public  void setInfoUsuarios(List<InfoUsuario> infoUsuarios) {
        this.infoUsuarios = infoUsuarios;
    }

}