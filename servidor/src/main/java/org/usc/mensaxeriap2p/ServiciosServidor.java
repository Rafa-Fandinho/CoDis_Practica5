package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Usuario;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;

//Implementación dos servizos remotos ofrecidos
public class ServiciosServidor extends UnicastRemoteObject implements RemotaServidor {

    public ServiciosServidor() throws RemoteException {
        super();
    }

    @Override
    public void conectar(Usuario usuario) {

    }

    @Override
    public void desconectar() {

    }

    @Override
    public ArrayList<Usuario> getUsuariosConectados() {
        return null;
    }

    @Override
    public InfoUsuario getInfoUsuario(Usuario usuario) {
        return null;
    }

    @Override
    public void rexistrar(InfoUsuario info) {

    }

    @Override
    public void login() {

    }

    @Override
    public void cambiarContraseña() {

    }

    @Override
    public void solicitarAmizade() {

    }

    @Override
    public void tramitarSolicitude(Boolean resposta) {

    }
}
