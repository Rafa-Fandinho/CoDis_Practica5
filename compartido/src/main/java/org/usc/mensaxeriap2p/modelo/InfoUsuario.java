package org.usc.mensaxeriap2p.modelo;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaPeer;

import java.io.Serial;
import java.io.Serializable;

public class InfoUsuario implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String username;
    private RemotaPeer peer; //referencia remota

    public String getUsername() {
        return username;
    }

    public RemotaPeer getPeer() {
        return peer;
    }

    public InfoUsuario(String username, RemotaPeer peer) {
        this.username = username;
        this.peer = peer;
    }
}
