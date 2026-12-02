package org.usc.mensaxeriap2p.interfacesRemotas;

public interface RemotaCliente {

    void notificarConexion();

    void notificarDesconexion();

    void actualizarUsuariosConectados();

    void notificarSolicitudeAmizade();

    void notificarRespostaSolicitude();

}
