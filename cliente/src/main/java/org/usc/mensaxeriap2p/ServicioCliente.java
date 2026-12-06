package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.gui.PantallaLogin;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Mensaje;
import org.usc.mensaxeriap2p.modelo.Solicitude;
import org.usc.mensaxeriap2p.gui.PantallaPrincipal;
import org.usc.mensaxeriap2p.gui.PantallaRegistro;
import org.usc.mensaxeriap2p.seguridad.CriptoRSA;

import javax.swing.*;
import java.rmi.RemoteException;
import java.security.KeyPair;
import java.security.PublicKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//Interactua con el servidor y se coordina con la GUI
public class ServicioCliente {
    private final RemotaServidor servidor;
    private RemotaCliente callbackCliente;
    private RemotaPeer servicioPeer;

    private PantallaLogin vistaLogin;
    private PantallaRegistro vistaRegistro;
    private PantallaPrincipal vistaPrincipal;

    private String usuarioActual;
    private KeyPair parClavesSesion;
    private String passwordActual;
    private final Map<String, InfoUsuario> amigosConectadosPorNombre = new ConcurrentHashMap<>();
    private final Map<String, Solicitude> solicitudesPorRemitente = new ConcurrentHashMap<>();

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
            if (this.callbackCliente == null) {
                this.callbackCliente = new CallbackServidor(this);
            }
            if (this.servicioPeer == null) {
                this.servicioPeer = new ServicioPeer(this);
            }

            List<InfoUsuario> amigosIniciales = servidor.login(
                    usuario,
                    password,
                    this.callbackCliente,
                    this.servicioPeer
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
            this.parClavesSesion = CriptoRSA.xerarParClaves();
            for(InfoUsuario info : amigosIniciales){
                String amigo= info.getUsername();
                amigosConectadosPorNombre.put(amigo,info);
            }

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

        vistaPrincipal.setOnEnviarMensajeP2P(this:: enviarMensaje);
        vistaPrincipal.setOnBuscarUsuarios(this::buscarUsuarios);
        vistaPrincipal.setOnSolicitarAmistad(this::solicitarAmistad);
        vistaPrincipal.setOnResponderSolicitud(this::responderSolicitud);
        vistaPrincipal.setOnCambiarNombreUsuario(this::cambiarNombreUsuario);
        vistaPrincipal.setOnCambiarClaveAcceso(this::cambiarClaveAcceso);
        vistaPrincipal.setOnCerrarSesion(this::cerrarSesion);

        vistaPrincipal.setVisible(true);

        List<String> nombresOnline = new ArrayList<>();
        for (InfoUsuario info : amigosIniciales) {
            nombresOnline.add(info.getUsername());
        }
        vistaPrincipal.establecerAmigosEnLinea(nombresOnline);

        cargarSolicitudesPendientes();
    }

    private void cargarSolicitudesPendientes() {
        try {
            List<Solicitude> pendientes = servidor.obtenerSolicitudesPendientes(usuarioActual, passwordActual);
            solicitudesPorRemitente.clear();
            List<PantallaPrincipal.SolicitudAmistadUI> uiList = new ArrayList<>();
            if (pendientes != null) {
                for (Solicitude s : pendientes) {
                    String remitente=s.getUsernameSolicitante();
                    if(remitente!=null) {
                        solicitudesPorRemitente.put(remitente, s);
                        uiList.add(new PantallaPrincipal.SolicitudAmistadUI(s.getUsernameSolicitante(),s.getId()));
                    }
                }
                vistaPrincipal.establecerSolicitudesRecibidas(uiList);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private List<String> buscarUsuarios(String fragmento) {
        if (fragmento == null || fragmento.isBlank() || servidor == null) {
            return List.of();
        }

        new Thread(() -> {
            try {
                List<String> resultados = servidor.atoparUsuarios(usuarioActual,fragmento.trim());
                List<String> filtrados = new ArrayList<>();
                if (resultados != null) {
                    for (String u : resultados) {
                        if (u != null && !u.isBlank() && !u.equalsIgnoreCase(usuarioActual)) {
                            filtrados.add(u);
                        }
                    }
                }
                if (vistaPrincipal != null) {
                    vistaPrincipal.mostrarCandidatosBusqueda(filtrados);
                }
            } catch (Exception e) {
                e.printStackTrace();
                if (vistaPrincipal != null) {
                    vistaPrincipal.mostrarCandidatosBusqueda(List.of());
                }
            }
        }, "rmi-buscar-usuarios").start();

        // Devolvemos la lista actual vacía de inmediato; la actualización llega asíncrona
        return List.of();
    }

    private void solicitarAmistad(String usuarioDestino) {
        try {
            servidor.solicitarAmizade(usuarioActual, passwordActual, usuarioDestino);
            vistaPrincipal.marcarSolicitudEnRevision(usuarioDestino);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void responderSolicitud(String remitente, String decision) {
        try {
            Solicitude s= solicitudesPorRemitente.get(remitente);
            if(s==null) {
                return;
            }
            String id=s.getId();
            Boolean acepta = "ACEPTAR".equalsIgnoreCase(decision);
            servidor.tramitarSolicitude(usuarioActual, passwordActual, id, acepta);
            solicitudesPorRemitente.remove(remitente);
            refrescarSolicitudesEnPantalla();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cambiarNombreUsuario(String nuevoNombre) {
        try {
            servidor.cambiarNombreUsuario(usuarioActual, passwordActual, nuevoNombre);
            this.usuarioActual = nuevoNombre;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cambiarClaveAcceso(String claveAnterior, String claveNueva) {
        try {
            servidor.cambiarContrasenha(usuarioActual, claveAnterior, claveNueva);
            this.passwordActual = claveNueva;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void cerrarSesion() {
        try {
            if (servidor != null && usuarioActual != null && passwordActual != null) {
                servidor.logout(usuarioActual, passwordActual);
                this.parClavesSesion = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            desexportarObjetosRemotos();
            limpiarEstadoSesion();

            SwingUtilities.invokeLater(() -> {
                if (vistaPrincipal != null) {
                    vistaPrincipal.dispose();
                    vistaPrincipal = null;
                }
                mostrarLogin();
            });
        }
    }

    private void desexportarObjetosRemotos() {
        try {
            if (callbackCliente != null) {
                java.rmi.server.UnicastRemoteObject.unexportObject(callbackCliente, true);
                callbackCliente = null;
            }
        } catch (Exception ignored) {
        }

        try {
            if (servicioPeer != null) {
                java.rmi.server.UnicastRemoteObject.unexportObject(servicioPeer, true);
                servicioPeer = null;
            }
        } catch (Exception ignored) {
        }
    }

    private void limpiarEstadoSesion() {
        this.usuarioActual = null;
        this.passwordActual = null;
        amigosConectadosPorNombre.clear();
        solicitudesPorRemitente.clear();
    }


    //-------------------> Métodos callback a los que llama el servidor <----------------------

    void onAmigoConectado(InfoUsuario info) {
        if (info == null || info.getUsername() == null) return;
        amigosConectadosPorNombre.put(info.getUsername(), info);
        refrescarAmigosEnPantalla();
    }

    void onAmigoDesconectado(String username) {
        if (username == null) return;
        amigosConectadosPorNombre.remove(username);
        refrescarAmigosEnPantalla();
    }

    void onActualizarAmigosConectados(List<InfoUsuario> amigos) {
        amigosConectadosPorNombre.clear();
        if (amigos != null) {
            for (InfoUsuario info : amigos) {
                if (info != null && info.getUsername() != null) {
                    amigosConectadosPorNombre.put(info.getUsername(), info);
                }
            }
        }
        refrescarAmigosEnPantalla();
    }

    void onNuevaSolicitud(Solicitude solicitude) {
        if (solicitude == null) return;
        String remitente = solicitude.getUsernameSolicitante();
        if (remitente != null) {
            solicitudesPorRemitente.put(remitente, solicitude);
        }
        refrescarSolicitudesEnPantalla();
    }

    void onRespuestaSolicitud(Solicitude solicitude) {
        if (solicitude == null) return;
        try {
            List<InfoUsuario> actualizados = servidor.obterAmigosConectados(usuarioActual, passwordActual);
            if (actualizados != null) {
                onActualizarAmigosConectados(actualizados);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        refrescarSolicitudesEnPantalla();
    }

    private void refrescarAmigosEnPantalla() {
        if (vistaPrincipal == null) return;
        vistaPrincipal.establecerAmigosEnLinea(amigosConectadosPorNombre.keySet());
    }

    private void refrescarSolicitudesEnPantalla() {
        if (vistaPrincipal == null) return;
        List<PantallaPrincipal.SolicitudAmistadUI> listaUI = new ArrayList<>();
        for (Solicitude s : solicitudesPorRemitente.values()) {
            listaUI.add(new PantallaPrincipal.SolicitudAmistadUI(s.getUsernameSolicitante(),s.getId()));
        }
        vistaPrincipal.establecerSolicitudesRecibidas(listaUI);
    }

    //-------------------> Métodos callback a los que llama el peer <----------------------

    private void enviarMensaje(String destinatario, String textoPlano) {
        if (parClavesSesion == null) {
            return;
        }
        try {
            RemotaPeer peerDestino = amigosConectadosPorNombre.get(destinatario).getPeer();
            PublicKey clavePublicaDestino = peerDestino.obterClavePublica();

            byte[] textoCifrado = CriptoRSA.cifrar(textoPlano, clavePublicaDestino);
            byte[] firma = CriptoRSA.asinar(textoCifrado, parClavesSesion.getPrivate());

            Mensaje mensaje = new Mensaje(usuarioActual, textoCifrado, firma);
            peerDestino.recibirMensajeSeguro(mensaje);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public PublicKey obterClavePublica() throws RemoteException {
        if (parClavesSesion == null) {
            throw new RemoteException("Sesión non iniciada ou sen claves RSA");
        }
        return parClavesSesion.getPublic();
    }

    public void recibirMensajeSeguro(Mensaje mensaje) throws RemoteException {
        try {
            PublicKey claveRemitente = amigosConectadosPorNombre.get(mensaje.getRemitente()).getPeer().obterClavePublica();
            if (claveRemitente == null) {
                throw new SecurityException("Non se atopou a clave pública de " + mensaje.getRemitente());
            }

            // Verificamos firma digital antes de descifrar
            boolean valida = CriptoRSA.verificarFirma(
                    mensaje.getTextoCifrado(),
                    mensaje.getFirma(),
                    claveRemitente
            );
            if (!valida) {
                throw new SecurityException("Firma dixital non válida de " + mensaje.getRemitente());
            }

            //Desciframos con la clave privada del destinatario
            String textoClaro = CriptoRSA.descifrar(
                    mensaje.getTextoCifrado(),
                    parClavesSesion.getPrivate()
            );

            if (vistaPrincipal != null) {
                vistaPrincipal.recibirMensajeP2P(mensaje.getRemitente(), textoClaro);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RemoteException("Erro ao verificar/descifrar mensaxe P2P", e);
        }
    }
}