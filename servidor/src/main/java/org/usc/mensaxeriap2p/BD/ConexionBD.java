package org.usc.mensaxeriap2p.BD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL =
            System.getenv().getOrDefault(
                    "DB_URL",
                    "jdbc:mysql://localhost:3306/mensaxeria"
            );

    private static final String USER =
            System.getenv().getOrDefault("DB_USER", "mensaxeria");

    private static final String PASSWORD =
            System.getenv().getOrDefault(
                    "DB_PASSWORD",
                    "mensaxeria_local"
            );

    private ConexionBD() {}

    public static Connection obterConexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}