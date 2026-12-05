package org.usc.mensaxeriap2p.seguridade;

public class XestorContrasenas {

    public boolean rexistrar(String username, String contrasenha){
        if(existeUsuario(username)){
            return false;
        }
        return true;
        //Se o nome xa existe na base de datos false
        //Se engadimos un novo usuario á BD con éxito, true
    }

    public boolean existeUsuario(String username){
        return false;
        //Mirar na BD se hai match
    }

    public boolean verificarContrasenha(String username, String contrasenha){
        return true;
        //Se non existe o usuario ou non matchea a contraseña, false
        //Se existe unha coincidencia exacta, true
    }

    public boolean cambiarContrasenha(String username, String contrasenhaActual, String contrasenhaNova){
        return true;
        //Se non existe o usuario, a contraseña actual non coincide ou hai un erro, false
        //Se actualizamos a contraseña con éxito, true
    }
}
