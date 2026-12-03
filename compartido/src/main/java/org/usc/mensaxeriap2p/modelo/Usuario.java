package org.usc.mensaxeriap2p.modelo;

public class Usuario {
    String username;
    String contrasenha;
    InfoUsuario info;

    public Usuario(String username){
        this.username = username;
    }

    public Usuario(String username, String contrasenha){
        this.username = username;
        this.contrasenha = contrasenha;
    }

    public Usuario(String username, String contrasenha, InfoUsuario info){
        this.username = username;
        this.contrasenha = contrasenha;
        this.info = info;
    }

}
