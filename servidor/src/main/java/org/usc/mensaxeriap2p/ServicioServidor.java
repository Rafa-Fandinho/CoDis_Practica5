package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

//Implementación dos servizos remotos ofrecidos
public class ServicioServidor extends UnicastRemoteObject implements RemotaServidor {

    RexistroUsuarios rexistro = new RexistroUsuarios();

    public ServicioServidor() throws RemoteException {
        super();
    }

    @Override
    public List<InfoUsuario> login(String username, String contrasenha, RemotaCliente callback, RemotaPeer peer) throws RemoteException {
        if(rexistro.consultarUsuarios().contains(username)){
            //Xerar algunha clase de excepción aquí
        }
        List<InfoUsuario> conectados = rexistro.obterInfo();
        InfoUsuario usuario = new InfoUsuario(username, peer);
        rexistro.anhadirUsuario(username, new SesionUsuario(usuario, callback));
        for(RemotaCliente r : rexistro.obterCallback()){    //Actualizar ao implementar amizades
            r.notificarConexion(usuario);
            r.actualizarAmigosConectados(rexistro.obterInfo());
        }
        return conectados;
    }

    @Override
    public Boolean logout(String username, String contrasenha) throws RemoteException {
        rexistro.borrarUsuario(username);   //Aquí recollemos o obxecto sesiónUsuario devolto para ver os seus amigos
        for(RemotaCliente r : rexistro.obterCallback()){    //Actualizar ao implementar amizades
            r.notificarDesconexion(username);
            r.actualizarAmigosConectados(rexistro.obterInfo());
        }
        return true;
    }

    @Override
    public List<InfoUsuario> obterAmigosConectados(String username, String contrasenha) throws RemoteException {
        return rexistro.obterInfo();
    }

    @Override
    public List<String> atoparUsuarios(String fragmentoUsername) throws RemoteException {
        return null;
    }

    @Override
    public void rexistrar(String username, String contrasenha) throws RemoteException {

    }

    @Override
    public boolean cambiarNombreUsuario(String nombreActual, String password, String nuevoNombre) throws RemoteException {
        return false;
    }

    @Override
    public void cambiarContrasenha(String username, String contrasenhaActual, String contrasenhaNova) throws RemoteException {

    }

    @Override
    public List<Solicitude> obtenerSolicitudesPendientes(String nombreUsuario, String password) throws RemoteException {
        return List.of();
    }

    @Override
    public void solicitarAmizade(String username, String contrasenha, String usernameDestinatario) throws RemoteException {

    }

    @Override
    public void tramitarSolicitude(String username, String contrasenha, String idSolicitude, Boolean resposta) throws RemoteException {

    }
}
