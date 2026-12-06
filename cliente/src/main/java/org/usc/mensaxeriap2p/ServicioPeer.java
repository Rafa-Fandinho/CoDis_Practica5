package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

//Se encarga de la comunicacion entre clientes
public class ServicioPeer extends UnicastRemoteObject implements RemotaPeer {
    private final ServicioCliente servicioCliente;

    public ServicioPeer(ServicioCliente servicioCliente) throws RemoteException {
        super();
        this.servicioCliente = servicioCliente;
    }

    @Override
    public void recibirMensaxe(String usernameEmisor, String mensaxe) throws RemoteException {
        servicioCliente.onMensajeP2PRecibido(usernameEmisor, mensaxe);
    }

    @Override
    public void recibirNotificacionActividade(String username) throws RemoteException {
        servicioCliente.onActividadPeerRecibida(username);
    }

    @Override
    public void recibirNotificacionEscribindo(String username, boolean escribindo) throws RemoteException {
        servicioCliente.onEscribiendoPeerRecibido(username, escribindo);
    }
}