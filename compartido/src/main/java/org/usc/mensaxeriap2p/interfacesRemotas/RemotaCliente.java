package org.usc.mensaxeriap2p.interfacesRemotas;

import java.rmi.Remote;

public interface RemotaCliente extends Remote {

    void notificarConexion();

    void notificarDesconexion();

    void actualizarUsuariosConectados();

    void notificarSolicitudeAmizade();

    void notificarRespostaSolicitude();

}
