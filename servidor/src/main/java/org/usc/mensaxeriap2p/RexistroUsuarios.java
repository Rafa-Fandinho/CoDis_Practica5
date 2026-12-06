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
        conectados.putIfAbsent(username, usuario);
    }

    public SesionUsuario desconectarUsuario(String username){
        return conectados.remove(username);
    }

    public synchronized InfoUsuario cambiarNomeUsuario(String nomeAntigo, String nomeNovo){
        SesionUsuario sesionNomeAntigo = conectados.get(nomeAntigo);
        InfoUsuario usuarioNomeAntigo = sesionNomeAntigo.getUsuario();
        InfoUsuario usuarioNomeNovo = new InfoUsuario(nomeNovo,usuarioNomeAntigo.getPeer());
        SesionUsuario sesionNomeNovo = new SesionUsuario(usuarioNomeNovo,sesionNomeAntigo.getCallback());
        conectados.remove(nomeAntigo);
        conectados.put(nomeNovo, sesionNomeNovo);
        return usuarioNomeNovo;
    }

    public SesionUsuario obterSesion(String username) {
        return conectados.get(username);
    }

    public boolean estaConectado(String username) {
        return conectados.containsKey(username);
    }

    public List<InfoUsuario> obterInfo(String username){
        List<InfoUsuario> lista = new ArrayList<>();

        for(String s : conectados.keySet()){
            if(amizades.sonAmigos(username, s)){
                lista.add(conectados.get(s).getUsuario());
            }
        }
        return new ArrayList<InfoUsuario>(lista);
    }
}
