package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.BD.XestorBD;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.util.*;

//Xestor das relacións de amizade entre usuarios
//Esta clase tiña unha funcionalidade antes de implementar a BD,
//Unha vez implementada esta é moi redundante pero deixeina por practicidade
public class XestorAmizades {

    private final XestorBD bd;

    public XestorAmizades(XestorBD bd) {
        this.bd = bd;
    }

    public Set<String> obterAmigos(String username){
        return bd.obterAmigos(username);
    }

    public List<Solicitude> obterSolicitudesPendentes(String username){
        return bd.solicitudesPendientesUsuario(username);
    }

    public boolean sonAmigos(String usernameA, String usernameB){
        return bd.sonAmigos(usernameA, usernameB);
    }

    public Solicitude solicitarAmizade(String solicitante, String destinatario) {
        return bd.rexistrarSolicitude(solicitante,destinatario);
    }

    public synchronized Solicitude tramitarSolicitude(String usernameDestinatario, String idSolicitude, boolean aceptar) {
        return bd.tramitarSolicitude(usernameDestinatario, idSolicitude, aceptar);
    }
}
