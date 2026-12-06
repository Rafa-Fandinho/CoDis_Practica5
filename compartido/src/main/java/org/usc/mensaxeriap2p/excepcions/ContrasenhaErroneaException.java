package org.usc.mensaxeriap2p.excepcions;

public class ContrasenhaErroneaException extends RuntimeException {

    public ContrasenhaErroneaException(){
        super("A contraseña introducida non coincide co usuario.");
    }
    public ContrasenhaErroneaException(String message) {
        super(message);
    }
}
