package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaCliente;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;

public class SesionUsuario {
    private final InfoUsuario usuario;
    private final RemotaCliente callback;

    public InfoUsuario getUsuario() {
        return usuario;
    }

    public RemotaCliente getCallback() {
        return callback;
    }

    public SesionUsuario(InfoUsuario usuario, RemotaCliente callback) {
        this.usuario = usuario;
        this.callback = callback;
    }
}
