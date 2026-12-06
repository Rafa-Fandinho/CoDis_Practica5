package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

//Implementacion dos obxectos remotos do cliente
public class CallbackServidor extends UnicastRemoteObject implements RemotaCliente {
    private final ServicioCliente servicioCliente;

    public CallbackServidor(ServicioCliente servicioCliente) throws RemoteException {
        super();
        this.servicioCliente = servicioCliente;
    }

    @Override
    public void notificarConexion(InfoUsuario info) throws RemoteException {
        servicioCliente.onAmigoConectado(info);
    }

    @Override
    public void notificarDesconexion(String username) throws RemoteException {
        servicioCliente.onAmigoDesconectado(username);
    }

    @Override
    public void actualizarAmigosConectados(List<InfoUsuario> amigos) throws RemoteException {
        servicioCliente.onActualizarAmigosConectados(amigos);
    }

    @Override
    public void notificarSolicitudeAmizade(Solicitude solicitude) throws RemoteException {
        servicioCliente.onNuevaSolicitud(solicitude);
    }

    @Override
    public void notificarRespostaSolicitude(Solicitude solicitude) throws RemoteException {
        servicioCliente.onRespuestaSolicitud(solicitude);
    }
}