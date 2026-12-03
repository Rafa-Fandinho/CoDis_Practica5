package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.Usuario;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.rmi.Naming;
import java.rmi.NotBoundException;

//Encargado da inicialización do cliente
public class ClienteMain {

    public static void main(String args[]) throws IOException {
        int RMIPort;
        String hostName;
        InputStreamReader is = new InputStreamReader(System.in);
        BufferedReader br = new BufferedReader(is);
        try {
            System.out.println("Introduce a dirección IP ou hostname a ser empregada:");
            hostName = br.readLine();
            if (hostName == null || hostName.trim().isEmpty()) {
                System.out.println(" [x] O host non pode estar baleiro.");
            }
            System.out.println("Introduce o porto para o rexistro RMI:");
            String portNum = br.readLine();
            RMIPort = Integer.parseInt(portNum);
            String registryURL = "rmi://" + hostName+ ":" + portNum + "/Mensaxeria";
            // find the remote object and cast it to an interface object
            RemotaServidor h = (RemotaServidor) Naming.lookup(registryURL);
            System.out.println("Lookup completado.");
            //ESTA LÓXICA DEBERÍA MOVERSE Á INTERFAZ GRÁFICA CANDO SE FAGA
            System.out.println("Introduce o teu nome de usuario:");
            String username = br.readLine();
            if (hostName == null || hostName.trim().isEmpty()) {
                System.out.println(" [x] O nome de usuario non pode estar baleiro.");
            }
            h.conectar(new Usuario(username));
        } catch (IOException e) {
            System.out.println("Excepción ao conectar o cliente: " + e);
        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        }
    }
}
