package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.gui.PantallaLogin;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;
import org.usc.mensaxeriap2p.gui.PantallaPrincipal;
import org.usc.mensaxeriap2p.gui.PantallaRegistro;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

//Interactua con el servidor y se coordina con la GUI
public class ServicioCliente {
    private final RemotaServidor servidor;
    private RemotaCliente callbackCliente;
    private RemotaPeer stubPeer;

    private PantallaLogin vistaLogin;
    private PantallaRegistro vistaRegistro;
    private PantallaPrincipal vistaPrincipal;

    private String usuarioActual;
    private String passwordActual;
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
                    this::login, //callback que se pasa a la pantallaLogin para activarse desde alli
                    this::mostrarRegistro //accion del boton Registrate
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
                    this::registro, //callback que se pasa a la pantallaRegistro para activarse desde alli
                    this::mostrarLogin //accion del boton volver
            );
            vistaRegistro.setVisible(true);
        });
    }

    private void login(String usuario, String password) {
        try {
            List<InfoUsuario> amigosIniciales = servidor.login(
                    usuario,
                    password,
                    callbackCliente,
                    stubPeer
            );

            if (amigosIniciales == null) {
                SwingUtilities.invokeLater(() -> {
                    if (vistaLogin != null) {
                        vistaLogin.setEstado("Usuario o contraseña incorrectos.");
                    }
                });
                return;
            }

            this.usuarioActual = usuario;
            this.passwordActual = password;

            SwingUtilities.invokeLater(() -> {
                if (vistaLogin != null) {
                    vistaLogin.dispose();
                }
                abrirPantallaPrincipal(amigosIniciales);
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
                    vistaRegistro.setEstado("Error en el registro: " + e.getMessage());
                }
            });
        }
    }

    private void abrirPantallaPrincipal(List<InfoUsuario> amigosIniciales) {
        vistaPrincipal = new PantallaPrincipal(usuarioActual);

        vistaPrincipal.setOnEnviarMensajeP2P(this::enviarMensajeP2P);
        vistaPrincipal.setOnSolicitarAmistad(this::solicitarAmistad);
        vistaPrincipal.setOnResponderSolicitud(this::responderSolicitud);
        vistaPrincipal.setOnCambiarNombreUsuario(this::cambiarNombreUsuario);
        vistaPrincipal.setOnCambiarClaveAcceso(this::cambiarClaveAcceso);

        vistaPrincipal.setVisible(true);

        List<String> nombresOnline = new ArrayList<>();
        for (InfoUsuario info : amigosIniciales) {
            // Ajusta info.getUsername() al getter de tu clase InfoUsuario
            nombresOnline.add(info.getUsername());
        }
        vistaPrincipal.establecerAmigosEnLinea(nombresOnline);

        cargarSolicitudesPendientes();
    }

    private void cargarSolicitudesPendientes() {
        try {
            List<Solicitude> pendientes = servidor.obtenerSolicitudesPendientes(usuarioActual, passwordActual);
            if (pendientes != null) {
                List<PantallaPrincipal.SolicitudAmistadUI> uiList = new ArrayList<>();
                for (Solicitude s : pendientes) {
                    // Ajusta los getters de tu clase Solicitude (ej. getRemitente(), getEstado())
                    uiList.add(new PantallaPrincipal.SolicitudAmistadUI(
                            s.getUsernameSolicitante(),
                            "Solicitud pendiente"
                    ));
                }
                vistaPrincipal.establecerSolicitudesRecibidas(uiList);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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
            servidor.solicitarAmizade(usuarioActual, passwordActual, usuarioDestino);
            vistaPrincipal.marcarSolicitudEnRevision(usuarioDestino);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void responderSolicitud(String remitente, String decision) {
        try {
            // Adapta al nombre de método de tu RemotaServidor ("ACEPTAR" / "RECHAZAR")
            servidor.tramitarSolicitude(usuarioActual, passwordActual, remitente, decision);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cambiarNombreUsuario(String nuevoNombre) {
        try {
            // Adapta al nombre de método de tu RemotaServidor
            servidor.cambiarNombreUsuario(usuarioActual, passwordActual, nuevoNombre);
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