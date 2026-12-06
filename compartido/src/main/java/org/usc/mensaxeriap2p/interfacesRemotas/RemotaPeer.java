package org.usc.mensaxeriap2p.interfacesRemotas;

import org.usc.mensaxeriap2p.modelo.Mensaje;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.security.PublicKey;


public interface RemotaPeer extends Remote {

    PublicKey obterClavePublica() throws RemoteException;
    void recibirMensajeSeguro(Mensaje mensaje) throws RemoteException;

}
