package org.usc.mensaxeriap2p.excepcions;

import java.sql.SQLException;

public class BDException extends RuntimeException {

    public BDException(){
        super("Erro na base de datos");
    }

    public BDException(SQLException e){
        super("Erro na base de datos", e);
    }

    public BDException(String message) {
        super(message);
    }
}
