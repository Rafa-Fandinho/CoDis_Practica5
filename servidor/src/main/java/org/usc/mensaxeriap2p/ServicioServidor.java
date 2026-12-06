package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.excepcions.CambioContrasenhaException;
import org.usc.mensaxeriap2p.excepcions.ContrasenhaErroneaException;
import org.usc.mensaxeriap2p.excepcions.UsernameEnUsoException;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;
import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;
import org.usc.mensaxeriap2p.seguridade.XestorContrasenas;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

//Implementación dos servizos remotos ofrecidos
public class ServicioServidor extends UnicastRemoteObject implements RemotaServidor {

    XestorContrasenas senhas = new XestorContrasenas();
    XestorAmizades amizades = new XestorAmizades();
    RexistroUsuarios rexistro = new RexistroUsuarios(amizades);

    public ServicioServidor() throws RemoteException {
        super();
    }

    @Override
    public List<InfoUsuario> login(String username, String contrasenha, RemotaCliente callback, RemotaPeer peer) throws RemoteException {
        if(!senhas.verificarContrasenha(username, contrasenha)){
            throw new ContrasenhaErroneaException();
        }
        List<InfoUsuario> conectados = rexistro.obterInfo(username);
        if(!rexistro.estaConectado(username)){
            InfoUsuario usuario = new InfoUsuario(username, peer);
            rexistro.anhadirUsuario(username, new SesionUsuario(usuario, callback));
            for(String s : amizades.obterAmigos(username)){
                if(rexistro.estaConectado(s)) {
                    RemotaCliente r = rexistro.obterSesion(s).getCallback();
                    r.notificarConexion(usuario);
                    r.actualizarAmigosConectados(rexistro.obterInfo(s));
                }
            }
            for(Solicitude s : amizades.obterSolicitudesPendentes(username)){
                callback.notificarSolicitudeAmizade(s);
            }
        }

        return conectados;
    }

    @Override
    public boolean logout(String username, String contrasenha) throws RemoteException {
        if(!senhas.verificarContrasenha(username, contrasenha)){
            throw new ContrasenhaErroneaException();
        }
        SesionUsuario sesionBorrada = rexistro.desconectarUsuario(username);
        for(String s : amizades.obterAmigos(username)){
            if(rexistro.estaConectado(s)) {
                RemotaCliente r = rexistro.obterSesion(s).getCallback();
                r.notificarDesconexion(username);
                r.actualizarAmigosConectados(rexistro.obterInfo(username));
            }
        }
        return true;
    }

    @Override
    public List<InfoUsuario> obterAmigosConectados(String username, String contrasenha) throws RemoteException {
        if(!senhas.verificarContrasenha(username, contrasenha)){
            throw new ContrasenhaErroneaException();
        }
        return rexistro.obterInfo(username);
    }

    @Override
    public List<String> atoparUsuarios(String fragmentoUsername) throws RemoteException {
        //Chamar á BD para realizar á búsqueda
        return null;
    }

    @Override
    public boolean rexistrar(String username, String contrasenha) throws RemoteException {
        if(senhas.existeUsuario(username)){
            throw new UsernameEnUsoException();
        }
        //Chamar á BD para realizar o rexistro
        //Facer o rexistro non exime de facer o login posteriormente
    }

    @Override
    public boolean cambiarNombreUsuario(String nombreActual, String password, String nuevoNombre) throws RemoteException {
        return false;
    }

    @Override
    public void cambiarContrasenha(String username, String contrasenhaActual, String contrasenhaNova) throws RemoteException {
        if(!senhas.verificarContrasenha(username, contrasenhaActual)){
            throw new ContrasenhaErroneaException();
        }
        if(!senhas.cambiarContrasenha(username, contrasenhaActual, contrasenhaNova)){
            throw new CambioContrasenhaException();
        }
    }

    @Override
    public void cambiarUsername(String usernameAntigo, String usernameNovo, String contrasenha) throws RemoteException{
        if(senhas.existeUsuario(usernameNovo)){
            throw new UsernameEnUsoException();
        }
        if(!senhas.verificarContrasenha(usernameAntigo, contrasenha)){
            throw new ContrasenhaErroneaException();
        }
        //Facer unha función de cambiar username
    }

    @Override
    public List<Solicitude> obtenerSolicitudesPendientes(String nombreUsuario, String password) throws RemoteException {
        return List.of();
    }

    @Override
    public void solicitarAmizade(String username, String contrasenha, String usernameDestinatario) throws RemoteException {
        if(!senhas.verificarContrasenha(username, contrasenha)){
            throw new ContrasenhaErroneaException();
        }
        Solicitude solicitude = amizades.solicitarAmizade(username,usernameDestinatario);
        if(rexistro.estaConectado(usernameDestinatario)){
            rexistro.obterSesion(usernameDestinatario).getCallback().notificarSolicitudeAmizade(solicitude);
        }
    }

    @Override
    public void tramitarSolicitude(String username, String contrasenha, String idSolicitude, Boolean resposta) throws RemoteException {
        if(!senhas.verificarContrasenha(username, contrasenha)){
            throw new ContrasenhaErroneaException();
        }
        Solicitude solicitude = amizades.tramitarSolicitude(username, idSolicitude,resposta);
        if(rexistro.estaConectado(username)){   //Este é o username correcto??
            rexistro.obterSesion(username).getCallback().notificarSolicitudeAmizade(solicitude);
            if(resposta){
                //Actualizar a lista de amigos en liña de ambos
            }
        }
    }
}
