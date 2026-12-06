package org.usc.mensaxeriap2p.interfacesRemotas;

import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface RemotaServidor extends Remote {

    //Realiza a conexión dun cliente ao sistema
    List<InfoUsuario> login(String username, String contrasenha, RemotaCliente callback, RemotaPeer peer) throws RemoteException;

    //Realiza a desconexión dun cliente do sistema
    boolean logout(String username, String contrasenha) throws RemoteException;

    //Obtén a lista de usuarios conectados
    List<InfoUsuario> obterAmigosConectados(String username, String contrasenha) throws RemoteException;

    //Obtén a información de contacto dun usuario
    List<String> atoparUsuarios(String fragmentoUsername) throws RemoteException;

    //Rexistrar a un novo usuario
    boolean rexistrar(String username, String contrasenha) throws RemoteException;

    //Cambiar el nombre de un usuario
    boolean cambiarNombreUsuario(String nombreActual, String password, String nuevoNombre) throws RemoteException;

    //Cambiar o username dun usuario xa rexistrado
    void cambiarUsername(String usernameAntigo, String UsernameNovo, String contrasenha) throws RemoteException;

    //Cambiar a contraseña dun usuario xa rexistrado
    void cambiarContrasenha(String username, String contrasenhaActual, String contrasenhaNova) throws RemoteException;

    //Obtener la lista de solicitudes pendientes
    List<Solicitude> obtenerSolicitudesPendientes(String nombreUsuario, String password) throws RemoteException;

    //Realizar unha solicitude de amizade a outro usuario
    void solicitarAmizade(String username, String contrasenha, String usernameDestinatario) throws RemoteException;

    //Responder a unha solicitude de amizade recibida
    void tramitarSolicitude(String username, String contrasenha, String idSolicitude, Boolean resposta) throws RemoteException;

}
