package org.usc.mensaxeriap2p.modelo;

import java.io.Serializable;

public class Mensaje implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String remitente;
    private final byte[] textoCifrado;
    private final byte[] firma;

    public Mensaje(String remitente, byte[] textoCifrado, byte[] firma) {
        this.remitente = remitente;
        this.textoCifrado = textoCifrado;
        this.firma = firma;
    }

    public String getRemitente() {
        return remitente;
    }

    public byte[] getTextoCifrado() {
        return textoCifrado;
    }

    public byte[] getFirma() {
        return firma;
    }
}