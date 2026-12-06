package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.BD.XestorBD;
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

    XestorBD bd = new XestorBD();
    XestorContrasenas senhas = new XestorContrasenas(bd);
    XestorAmizades amizades = new XestorAmizades(bd);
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
        if(sesionBorrada == null){
            return false;
        }
        for(String s : amizades.obterAmigos(username)){
            if(rexistro.estaConectado(s)) {
                RemotaCliente r = rexistro.obterSesion(s).getCallback();
                r.notificarDesconexion(username);
                r.actualizarAmigosConectados(rexistro.obterInfo(s));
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
    public List<String> atoparUsuarios(String username, String fragmentoUsername) throws RemoteException {
        return bd.buscarUsuarioNomeParcial(username, fragmentoUsername);
    }

    @Override
    public boolean rexistrar(String username, String contrasenha) throws RemoteException {
        if(senhas.existeUsuario(username)){
            throw new UsernameEnUsoException();
        }
        return senhas.rexistrar(username, contrasenha);
    }

    @Override
    public boolean cambiarNombreUsuario(String nombreActual, String password, String nuevoNombre) throws RemoteException {
        if(senhas.existeUsuario(nuevoNombre)){
            throw new UsernameEnUsoException();
        }
        if(!senhas.verificarContrasenha(nombreActual, password)){
            throw new ContrasenhaErroneaException();
        }
        if(bd.actualizarUsername(nombreActual, nuevoNombre)){
            InfoUsuario usuario = rexistro.cambiarNomeUsuario(nombreActual,nuevoNombre);
            for(String s : amizades.obterAmigos(nuevoNombre)){
                if(rexistro.estaConectado(s)) {
                    RemotaCliente r = rexistro.obterSesion(s).getCallback();
                    r.notificarDesconexion(nombreActual);
                    r.notificarConexion(usuario);
                    r.actualizarAmigosConectados(rexistro.obterInfo(s));
                }
            }
            return true;
        }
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
    public List<Solicitude> obtenerSolicitudesPendientes(String nombreUsuario, String password) throws RemoteException {
        if(!senhas.verificarContrasenha(nombreUsuario, password)){
            throw new ContrasenhaErroneaException();
        }
        return bd.solicitudesPendientesUsuario(nombreUsuario);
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
        String solicitante = solicitude.getUsernameSolicitante();

        if (rexistro.estaConectado(solicitante)) {
            rexistro.obterSesion(solicitante).getCallback().notificarRespostaSolicitude(solicitude);
            if(resposta){
                rexistro.obterSesion(solicitante).getCallback().actualizarAmigosConectados(rexistro.obterInfo(solicitante));
            }
        }
        if (resposta && rexistro.estaConectado(username)) {
            rexistro.obterSesion(username).getCallback()
                    .actualizarAmigosConectados(rexistro.obterInfo(username));
        }
    }
}
