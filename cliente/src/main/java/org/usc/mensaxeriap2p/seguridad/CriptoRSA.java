package org.usc.mensaxeriap2p.seguridad;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import javax.crypto.Cipher;

public class CriptoRSA {

    private static final String ALGORITMO_CLAVE = "RSA";
    private static final String TRANSFORMACION_CIFRADO = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final String ALGORITMO_FIRMA = "SHA256withRSA";
    private static final int TAMANO_CLAVE = 2048;

    public static KeyPair xerarParClaves() throws GeneralSecurityException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance(ALGORITMO_CLAVE);
        generator.initialize(TAMANO_CLAVE);
        return generator.generateKeyPair();
    }

    public static byte[] cifrar(String textoPlano, PublicKey clavePublicaDestinatario)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION_CIFRADO);
        cipher.init(Cipher.ENCRYPT_MODE, clavePublicaDestinatario);
        return cipher.doFinal(textoPlano.getBytes(StandardCharsets.UTF_8));
    }

    public static String descifrar(byte[] datosCifrados, PrivateKey clavePrivadaPropia)
            throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance(TRANSFORMACION_CIFRADO);
        cipher.init(Cipher.DECRYPT_MODE, clavePrivadaPropia);
        byte[] bytesPlanos = cipher.doFinal(datosCifrados);
        return new String(bytesPlanos, StandardCharsets.UTF_8);
    }

    public static byte[] asinar(byte[] datosCifrados, PrivateKey clavePrivadaRemitente)
            throws GeneralSecurityException {
        Signature signature = Signature.getInstance(ALGORITMO_FIRMA);
        signature.initSign(clavePrivadaRemitente);
        signature.update(datosCifrados);
        return signature.sign();
    }

    public static boolean verificarFirma(byte[] datosCifrados, byte[] firma, PublicKey clavePublicaRemitente)
            throws GeneralSecurityException {
        Signature signature = Signature.getInstance(ALGORITMO_FIRMA);
        signature.initVerify(clavePublicaRemitente);
        signature.update(datosCifrados);
        return signature.verify(firma);
    }
}