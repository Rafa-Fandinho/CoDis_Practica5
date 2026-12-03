package org.usc.mensaxeriap2p.interfacesRemotas;

import java.rmi.Remote;

public interface RemotaPeer extends Remote {

    void recibirMensaxe();

    void recibirNotificacionActividade();

    void recibirNotificacionEscribindo();
}
