package org.usc.mensaxeriap2p.rede;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

//Implementación dos obxectos remotos do cliente
public class CallbackServidor extends UnicastRemoteObject implements RemotaCliente {
    public CallbackServidor() throws RemoteException {
        super();
    }

    @Override
    public void notificarConexion(InfoUsuario info) throws RemoteException {

    }

    @Override
    public void notificarDesconexion(String username) throws RemoteException {

    }

    @Override
    public void actualizarAmigosConectados(List<InfoUsuario> info) throws RemoteException {

    }

    @Override
    public void notificarSolicitudeAmizade(Solicitude solicitude) throws RemoteException {

    }

    @Override
    public void notificarRespostaSolicitude(Solicitude solicitude) throws RemoteException {

    }
}
