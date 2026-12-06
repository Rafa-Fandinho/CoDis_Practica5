package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

//Xestión dos usuarios conectados
public class RexistroUsuarios {
    private final Map<String, SesionUsuario> conectados = new ConcurrentHashMap<>();
    private final XestorAmizades amizades;

    public RexistroUsuarios(XestorAmizades amizades) {
        this.amizades = amizades;
    }

    public void anhadirUsuario(String username, SesionUsuario usuario) {
        conectados.put(username,usuario);   //Pode ser un problema se o mesmo usuario realiza login varias veces, pero paréceme improbable
    }

    public SesionUsuario desconectarUsuario(String username){
        return conectados.remove(username);
    }

    public Set<String> consultarUsuarios() {
        return conectados.keySet();
    }

    public SesionUsuario obterSesion(String username) {
        return conectados.get(username);
    }

    public boolean estaConectado(String username) {
        return conectados.containsKey(username);
    }

    public List<InfoUsuario> obterInfo(String username){   //Adaptar ao implementar as amizades!!
        List<InfoUsuario> lista = new ArrayList<>();

        for(String s : conectados.keySet()){
            if(amizades.sonAmigos(username, s)){
                lista.add(conectados.get(s).getUsuario());
            }
        }
        return new ArrayList<InfoUsuario>(lista);
    }

    public List<RemotaCliente> obterCallback(String username){
        List<RemotaCliente> lista = new ArrayList<>();
        for(String s : conectados.keySet()){
            if(amizades.sonAmigos(username, s)){
                lista.add(conectados.get(s).getCallback());
            }
        }
        return new ArrayList<RemotaCliente>(lista);
    }
}
