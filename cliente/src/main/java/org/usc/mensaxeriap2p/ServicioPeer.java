package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.function.BiConsumer;

//Encargado da comunicación entre clientes
public class ServicioPeer extends UnicastRemoteObject implements RemotaPeer {
    private final BiConsumer<String, String> onMensajeRecibido;

    public ServicioPeer(BiConsumer<String, String> onMensajeRecibido) throws RemoteException {
        super();
        this.onMensajeRecibido = onMensajeRecibido;
    }

    @Override
    public void recibirMensaxe(String usernameEmisor, String mensaxe) throws RemoteException {
        if (onMensajeRecibido != null) {
            onMensajeRecibido.accept(usernameEmisor, mensaxe);
        }
    }

    @Override
    public void recibirNotificacionActividade(String username) throws RemoteException {

    }

    @Override
    public void recibirNotificacionEscribindo(String username, boolean escribindo) throws RemoteException {

    }
}
