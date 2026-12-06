package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;
import org.usc.mensaxeriap2p.modelo.Mensaje;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.PublicKey;

//Se encarga de la comunicacion entre clientes
public class ServicioPeer extends UnicastRemoteObject implements RemotaPeer {
    private final ServicioCliente servicioCliente;

    public ServicioPeer(ServicioCliente servicioCliente) throws RemoteException {
        super();
        this.servicioCliente = servicioCliente;
    }

    @Override
    public PublicKey obterClavePublica() throws RemoteException {
         return servicioCliente.obterClavePublica();
    }

    @Override
    public void recibirMensajeSeguro(Mensaje mensaje) throws RemoteException {
       servicioCliente.recibirMensajeSeguro(mensaje);
    }

}