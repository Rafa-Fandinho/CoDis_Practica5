package org.usc.mensaxeriap2p.BD;

import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.util.Set;

public class XestorBD {

    public String buscarIDUsuario(String username){
        return null; //Devolvemos a id de usuario
    }

    public String buscarContrasenhaUsuario(String username){
        return null;
    }   //A idea é comprobala no xestor, e aquí devolver a contraseña codificada

    public Set<InfoUsuario> buscarUsuarioNomeParcial(String fragmentoUsername){
        return null;
    }

    public Boolean rexistrarUsuario(String username, String contrasenha){
        return true;
    }

    public Boolean actualizarContrasenha(String username, String contrasenhaNova){
        return true;
    }

    public Boolean actualizarUsername(String username, String userNovo){
        return true;
    }

    public Solicitude buscarSolicitude(String id){
        return null;
    }

    public Set<Solicitude> solicitudesPendientesUsuario(String username){
        return null;
    }

    public Boolean rexistrarAmizade(String username1, String username2){
        return true;
    }

    public Boolean borrarSolicitude(String id){
        return true;
    }

    public String buscarAmizade(String username1, String username2){
        return null; //Deberíamos devolver o id
    }

}
