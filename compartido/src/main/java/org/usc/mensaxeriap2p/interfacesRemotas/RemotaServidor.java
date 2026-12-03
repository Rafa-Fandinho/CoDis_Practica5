package org.usc.mensaxeriap2p.interfacesRemotas;

import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Usuario;

import java.rmi.Remote;
import java.util.ArrayList;

public interface RemotaServidor extends Remote {

    //Realiza a conexión dun cliente ao sistema
    void conectar(Usuario usuario);

    //Realiza a desconexión dun cliente do sistema
    void desconectar();

    //Obtén a lista de usuarios conectados
    ArrayList<Usuario> getUsuariosConectados();

    //Obtén a información de contacto dun usuario
    InfoUsuario getInfoUsuario(Usuario usuario);

    //Rexistrar a un novo usuario
    void rexistrar(InfoUsuario info);

    //Realizar o login dun usuario xa rexistrado
    void login();

    //Cambiar a contraseña dun usuario xa rexistrado
    void cambiarContraseña();

    //Realizar unha solicitude de amizade a outro usuario
    void solicitarAmizade();

    //Responder a unha solicitude de amizade recibida
    void tramitarSolicitude(Boolean resposta);

}
