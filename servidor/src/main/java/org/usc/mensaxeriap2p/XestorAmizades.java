package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.util.*;

//Xestor das relacións de amizade entre usuarios
public class XestorAmizades {
    private final Map<String, Set<String>> amizades = new HashMap<>();  //Máis tarde hai que facela persistente
    private final Map<String, Set<Solicitude>> solicitudes = new HashMap<>();    //Mais tarde hai que facela persistente

    private void engadirAmizade(String usuarioA, String usuarioB) {
        amizades.computeIfAbsent(usuarioA, k -> new HashSet<>()).add(usuarioB);
        amizades.computeIfAbsent(usuarioB, k -> new HashSet<>()).add(usuarioA);
    }

    public Set<String> obterAmigos(String username){
        return amizades.get(username);  //Problemático se o nome non está na lista
    }

    public Set<Solicitude> obterSolicitudesPendentes(String username){
        return solicitudes.get(username);   //Despois cambiarémolo por unha consulta á BD
    }

    public boolean sonAmigos(String usernameA, String usernameB){
        return true;
        //Consultar na BD a relación despois
    }

    public Solicitude solicitarAmizade(String solicitante, String destinatario) {
        Solicitude solicitude = new Solicitude(solicitante,destinatario);
        //Aaaa;
        return  solicitude;
    }

    public synchronized Solicitude tramitarSolicitude(String usernameDestinatario, String idSolicitude, boolean aceptar) {
        Solicitude solicitude = //xestorBD.buscarSolicitude
        if(aceptar){
            //Engadir amizade na BD
        }
        //Borrar a solicitude na BD (unha vez resolta, non é necesario mantela)
        return solicitude;
    }
    //Hai tamén que implementar comprobacións como que non te solicitas a ti mesmo ou que os usuarios existen etc.
}
