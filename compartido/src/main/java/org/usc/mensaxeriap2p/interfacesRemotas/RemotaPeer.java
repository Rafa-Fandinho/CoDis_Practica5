package org.usc.mensaxeriap2p.interfacesRemotas;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface RemotaPeer extends Remote {

    void recibirMensaxe(String usernameEmisor, String mensaxe) throws RemoteException;  //Tal e como está, non é seguro

    void recibirNotificacionActividade(String username) throws RemoteException;

    void recibirNotificacionEscribindo(String username, boolean escribindo) throws RemoteException;
}
