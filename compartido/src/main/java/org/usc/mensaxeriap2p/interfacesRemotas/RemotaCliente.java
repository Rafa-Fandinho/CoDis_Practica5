package org.usc.mensaxeriap2p.interfacesRemotas;

import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RemotaCliente extends Remote {

    void notificarConexion(InfoUsuario info) throws RemoteException;

    void notificarDesconexion(String Username) throws RemoteException;

    void actualizarAmigosConectados(List<InfoUsuario> amigos) throws RemoteException;

    void notificarSolicitudeAmizade(Solicitude solicitude) throws RemoteException;

    void notificarRespostaSolicitude(Solicitude solicitude) throws RemoteException;

}
