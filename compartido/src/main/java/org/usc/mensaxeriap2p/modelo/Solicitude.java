package org.usc.mensaxeriap2p.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

public class Solicitude implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String id;
    private String usernameSolicitante;
    private String usernameDestinatario;
    private long momentoCreacion;

    public Solicitude(String usernameSolicitante, String usernameDestinatario) {
        this.id = UUID.randomUUID().toString();
        this.usernameSolicitante = usernameSolicitante;
        this.usernameDestinatario = usernameDestinatario;
        this.momentoCreacion = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public String getUsernameSolicitante() {
        return usernameSolicitante;
    }

    public String getUsernameDestinatario() {
        return usernameDestinatario;
    }

    public long getMomentoCreacion() {
        return momentoCreacion;
    }
}
