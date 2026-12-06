
package org.usc.mensaxeriap2p.seguridade;

import org.usc.mensaxeriap2p.BD.XestorBD;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

public class XestorContrasenas {

    private static final int ITERACIONS = 210_000;
    private static final int LONXITUDE_HASH = 256;
    private static final int LONXITUDE_SAL = 16;

    private final SecureRandom random = new SecureRandom();
    private final XestorBD bd;

    public XestorContrasenas(XestorBD bd) {
        this.bd = bd;
    }

    private String xerarHash(String contrasenha) {
        try {
            byte[] sal = new byte[LONXITUDE_SAL];
            random.nextBytes(sal);

            PBEKeySpec spec = new PBEKeySpec(
                    contrasenha.toCharArray(),
                    sal,
                    ITERACIONS,
                    LONXITUDE_HASH
            );

            byte[] hash = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            spec.clearPassword();

            return ITERACIONS + "$"
                    + Base64.getEncoder().encodeToString(sal) + "$"
                    + Base64.getEncoder().encodeToString(hash);

        } catch (Exception e) {
            throw new RuntimeException("Erro ao xerar o hash", e);
        }
    }

    private boolean comprobarHash(String contrasenha, String almacenado) {
        try {
            String[] partes = almacenado.split("\\$");

            int iteracions = Integer.parseInt(partes[0]);
            byte[] sal = Base64.getDecoder().decode(partes[1]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[2]);

            PBEKeySpec spec = new PBEKeySpec(
                    contrasenha.toCharArray(),
                    sal,
                    iteracions,
                    hashEsperado.length * 8
            );

            byte[] hashObtido = SecretKeyFactory
                    .getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec)
                    .getEncoded();

            spec.clearPassword();

            return MessageDigest.isEqual(hashEsperado, hashObtido);

        } catch (Exception e) {
            return false;
        }
    }

    public boolean rexistrar(String username, String contrasenha) {
        if (username == null || username.isBlank() || contrasenha == null || contrasenha.isEmpty()) {
            return false;
        }
        return bd.rexistrarUsuario(username, xerarHash(contrasenha));
    }

    public boolean existeUsuario(String username) {
        return bd.buscarIDUsuario(username) != null;
    }

    public boolean verificarContrasenha(String username, String contrasenha) {
        if (contrasenha == null) {
            return false;
        }
        String hash = bd.buscarHashContrasenha(username);
        return hash != null && comprobarHash(contrasenha, hash);
    }

    public boolean cambiarContrasenha(String username, String contrasenhaActual, String contrasenhaNova) {
        if (!verificarContrasenha(username, contrasenhaActual)) {
            return false;
        }
        if (contrasenhaNova == null || contrasenhaNova.isEmpty()) {
            return false;
        }
        return bd.actualizarHashContrasenha(username, xerarHash(contrasenhaNova));
    }
}
