package org.usc.mensaxeriap2p.excepcions;

public class UsernameEnUsoException extends RuntimeException {

    public UsernameEnUsoException() {
        super("O username introducido xa está en uso!");
    }

    public UsernameEnUsoException(String mensaxe) {
        super(mensaxe);
    }
}