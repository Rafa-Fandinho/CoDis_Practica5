package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

//Encargado da comunicación entre clientes
public class ServicioPeer extends UnicastRemoteObject implements RemotaPeer {
    public ServicioPeer() throws RemoteException {
        super();
    }

    @Override
    public void recibirMensaxe(String usernameEmisor, String mensaxe) throws RemoteException {

    }

    @Override
    public void recibirNotificacionActividade(String username) throws RemoteException {

    }

    @Override
    public void recibirNotificacionEscribindo(String username, boolean escribindo) throws RemoteException {

    }
}
