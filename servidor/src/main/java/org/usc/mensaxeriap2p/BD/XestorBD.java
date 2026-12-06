package org.usc.mensaxeriap2p.BD;

import org.usc.mensaxeriap2p.excepcions.BDException;
import org.usc.mensaxeriap2p.modelo.Solicitude;

import java.sql.*;
import java.util.*;

public class XestorBD {

    private Connection conectar() throws SQLException {
        return ConexionBD.obterConexion();
    }

    public Long buscarIDUsuario(String username){
        String sql = "SELECT id FROM usuarios WHERE username = ?";

        try(Connection c = conectar();
            PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()){
                if(rs.next()){
                    return rs.getLong("id");
                }
                return null;
            }
        } catch (SQLException e){
            throw new BDException(e);
        }
    }

    private Solicitude crearSolicitude(ResultSet rs) throws SQLException {
        Timestamp fecha = rs.getTimestamp("momento_creacion");

        return new Solicitude(
                rs.getString("id"),
                rs.getString("emisor"),
                rs.getString("destinatario"),
                fecha.getTime()
        );
    }

    private Long buscarIDUsuario(Connection c, String username) throws SQLException {
        String sql = "SELECT id FROM usuarios WHERE username = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong("id") : null;
            }
        }
    }

    private boolean sonAmigos(Connection c, String username1, String username2) throws SQLException {
        String sql = """
            SELECT 1
            FROM amizades a
            JOIN usuarios u1 ON u1.id = a.usuario1_id
            JOIN usuarios u2 ON u2.id = a.usuario2_id
            WHERE (u1.username = ? AND u2.username = ?)
               OR (u1.username = ? AND u2.username = ?)
            """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username1);
            ps.setString(2, username2);
            ps.setString(3, username2);
            ps.setString(4, username1);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private Solicitude buscarSolicitude(Connection c, String id) throws SQLException {
        String sql = """
            SELECT s.id, emisor.username AS emisor,
                   destinatario.username AS destinatario,
                   s.momento_creacion
            FROM solicitudes s
            JOIN usuarios emisor ON emisor.id = s.emisor_id
            JOIN usuarios destinatario ON destinatario.id = s.destinatario_id
            WHERE s.id = ?
            """;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? crearSolicitude(rs) : null;
            }
        }
    }

    public String buscarHashContrasenha(String username){
        String sql = """
                SELECT password_hash
                FROM usuarios
                WHERE username = ?
                """;

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("password_hash") : null;
            }

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public List<String> buscarUsuarioNomeParcial(String username, String fragmentoUsername){
        String sql = """
                SELECT username
                FROM usuarios
                WHERE username LIKE ?
                ORDER BY username
                """;

        List<String> resultado = new ArrayList<>();

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, fragmentoUsername + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if(!sonAmigos(username,rs.getString("username"))){
                        resultado.add(rs.getString("username"));
                    }
                }
            }

            return resultado;

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public Boolean rexistrarUsuario(String username, String contrasenhaHash){
        String sql = """
                INSERT INTO usuarios (username, password_hash)
                VALUES (?, ?)
                """;

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, contrasenhaHash);

            return ps.executeUpdate() == 1;

        } catch (SQLIntegrityConstraintViolationException e) {
            return false; // Username duplicado
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                return false;
            }
            throw new BDException(e);
        }
    }

    public Boolean actualizarHashContrasenha(String username, String contrasenhaNovaHash){
        String sql = """
                UPDATE usuarios
                SET password_hash = ?
                WHERE username = ?
                """;

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, contrasenhaNovaHash);
            ps.setString(2, username);

            return ps.executeUpdate() == 1;

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public Boolean actualizarUsername(String username, String userNovo){
        String sql = """
                UPDATE usuarios
                SET username = ?
                WHERE username = ?
                """;

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, userNovo);
            ps.setString(2, username);

            return ps.executeUpdate() == 1;

        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                return false;
            }
            throw new BDException(e);
        }
    }

    public Set<String> obterAmigos(String username){
        String sql = """
                SELECT u.username
                FROM amizades a
                JOIN usuarios actual
                    ON actual.id IN (a.usuario1_id, a.usuario2_id)
                JOIN usuarios u
                    ON u.id = CASE
                        WHEN a.usuario1_id = actual.id THEN a.usuario2_id
                        ELSE a.usuario1_id
                    END
                WHERE actual.username = ?
                """;

        Set<String> resultado = new HashSet<>();

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(rs.getString("username"));
                }
            }

            return resultado;

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public boolean sonAmigos(String username1, String username2){
        String sql = """
                SELECT 1
                FROM amizades a
                JOIN usuarios u1 ON u1.id = a.usuario1_id
                JOIN usuarios u2 ON u2.id = a.usuario2_id
                WHERE (u1.username = ? AND u2.username = ?)
                   OR (u1.username = ? AND u2.username = ?)
                """;

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username1);
            ps.setString(2, username2);
            ps.setString(3, username2);
            ps.setString(4, username1);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public Solicitude buscarSolicitude(String id){
        String sql = """
                SELECT s.id, emisor.username AS emisor,
                       destinatario.username AS destinatario,
                       s.momento_creacion
                FROM solicitudes s
                JOIN usuarios emisor ON emisor.id = s.emisor_id
                JOIN usuarios destinatario ON destinatario.id = s.destinatario_id
                WHERE s.id = ?
                """;

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return crearSolicitude(rs);
            }

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public List<Solicitude> solicitudesPendientesUsuario(String username){
        String sql = """
                SELECT s.id, emisor.username AS emisor,
                       destinatario.username AS destinatario,
                       s.momento_creacion
                FROM solicitudes s
                JOIN usuarios emisor ON emisor.id = s.emisor_id
                JOIN usuarios destinatario ON destinatario.id = s.destinatario_id
                WHERE destinatario.username = ?
                ORDER BY s.momento_creacion
                """;

        List<Solicitude> resultado = new ArrayList<>();

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(crearSolicitude(rs));
                }
            }

            return resultado;

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public Solicitude rexistrarSolicitude(String emisor, String destinatario) {
        if (emisor.equals(destinatario)) {
            throw new IllegalArgumentException(
                    "Non podes solicitar amizade a ti mesmo"
            );
        }

        String uuid = UUID.randomUUID().toString();

        String sql = """
                INSERT INTO solicitudes
                    (id, emisor_id, destinatario_id)
                VALUES (?, ?, ?)
                """;

        try (Connection c = conectar()) {
            c.setAutoCommit(false);

            try {
                Long idEmisor = buscarIDUsuario(c,emisor);
                Long idDestinatario = buscarIDUsuario(c,destinatario);

                if (idEmisor == null || idDestinatario == null) {
                    throw new IllegalArgumentException("Usuario inexistente");
                }

                if (sonAmigos(c,emisor, destinatario)) {
                    throw new IllegalStateException("Xa son amigos");
                }

                String comprobar = """
                        SELECT 1
                        FROM solicitudes
                        WHERE (emisor_id = ? AND destinatario_id = ?)
                           OR (emisor_id = ? AND destinatario_id = ?)
                        FOR UPDATE
                        """;

                try (PreparedStatement ps = c.prepareStatement(comprobar)) {
                    ps.setLong(1, idEmisor);
                    ps.setLong(2, idDestinatario);
                    ps.setLong(3, idDestinatario);
                    ps.setLong(4, idEmisor);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            throw new IllegalStateException(
                                    "Xa existe unha solicitude pendente"
                            );
                        }
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setString(1, uuid);
                    ps.setLong(2, idEmisor);
                    ps.setLong(3, idDestinatario);
                    ps.executeUpdate();
                }

                c.commit();

                return buscarSolicitude(c,uuid);

            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

    public Boolean rexistrarAmizade(String username1, String username2){
        if (username1.equals(username2)) {
            return false;
        }

        Long id1 = buscarIDUsuario(username1);
        Long id2 = buscarIDUsuario(username2);

        if (id1 == null || id2 == null) {
            return false;
        }

        long menor = Math.min(id1, id2);
        long maior = Math.max(id1, id2);

        String sql = """
                INSERT INTO amizades (usuario1_id, usuario2_id)
                VALUES (?, ?)
                """;

        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setLong(1, menor);
            ps.setLong(2, maior);

            return ps.executeUpdate() == 1;

        } catch (SQLIntegrityConstraintViolationException e) {
            return false; // Xa existía a amizade
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState())) {
                return false;
            }
            throw new BDException(e);
        }
    }

    public Solicitude tramitarSolicitude(
            String usernameDestinatario,
            String idSolicitude,
            boolean aceptar
    ) {
        String consulta = """
                SELECT s.id, emisor.username AS emisor,
                       destinatario.username AS destinatario,
                       s.emisor_id, s.destinatario_id,
                       s.momento_creacion
                FROM solicitudes s
                JOIN usuarios emisor ON emisor.id = s.emisor_id
                JOIN usuarios destinatario ON destinatario.id = s.destinatario_id
                WHERE s.id = ?
                FOR UPDATE
                """;

        try (Connection c = conectar()) {
            c.setAutoCommit(false);

            try {
                Solicitude solicitude;
                long idEmisor;
                long idDestinatario;

                try (PreparedStatement ps = c.prepareStatement(consulta)) {
                    ps.setString(1, idSolicitude);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException(
                                    "Solicitude inexistente"
                            );
                        }

                        solicitude = crearSolicitude(rs);
                        idEmisor = rs.getLong("emisor_id");
                        idDestinatario = rs.getLong("destinatario_id");
                    }
                }

                if (!solicitude.getUsernameDestinatario()
                        .equals(usernameDestinatario)) {
                    throw new SecurityException(
                            "Non es o destinatario desta solicitude"
                    );
                }

                if (aceptar) {
                    long menor = Math.min(idEmisor, idDestinatario);
                    long maior = Math.max(idEmisor, idDestinatario);

                    String amizade = """
                            INSERT INTO amizades (usuario1_id, usuario2_id)
                            VALUES (?, ?)
                            """;

                    try (PreparedStatement ps = c.prepareStatement(amizade)) {
                        ps.setLong(1, menor);
                        ps.setLong(2, maior);
                        ps.executeUpdate();
                    }
                }

                try (PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM solicitudes WHERE id = ?")) {
                    ps.setString(1, idSolicitude);
                    ps.executeUpdate();
                }

                c.commit();
                return solicitude;

            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }

        } catch (SQLException e) {
            throw new BDException(e);
        }
    }

}
