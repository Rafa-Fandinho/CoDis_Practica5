package org.usc.mensaxeriap2p.excepcions;

public class CambioContrasenhaException extends RuntimeException {

    public CambioContrasenhaException(){
        super("Ocorreu un erro inesperado. O cambio de contraseña non puido ser efectuado.");
    }

    public CambioContrasenhaException(String message) {
        super(message);
    }
}
