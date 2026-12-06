package org.usc.mensaxeriap2p;

import org.usc.mensaxeriap2p.interfacesRemotas.RemotaServidor;
import org.usc.mensaxeriap2p.modelo.InfoUsuario;
import org.usc.mensaxeriap2p.rede.CallbackServidor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.rmi.Naming;
import java.rmi.NotBoundException;
import java.util.ArrayList;
import java.util.List;

//Punto de entrada del cliente
public class ClienteMain {

    public static void main(String args[]) throws IOException {
        int RMIPort;
        String hostName;
        InputStreamReader is = new InputStreamReader(System.in);
        BufferedReader br = new BufferedReader(is);
        try {
            System.out.println("Introduce a dirección IP ou hostname do servizo RMI consumido:");
            hostName = br.readLine();
            if (hostName == null || hostName.trim().isEmpty()) {
                System.out.println(" [x] O host non pode estar baleiro.");
            }
            System.out.println("Introduce o porto para o rexistro RMI:");
            String portNum = br.readLine();
            RMIPort = Integer.parseInt(portNum);
            String registryURL = "rmi://" + hostName+ ":" + portNum + "/Mensaxeria";
            // find the remote object and cast it to an interface object
            RemotaServidor servidor = (RemotaServidor) Naming.lookup(registryURL);
            System.out.println("Lookup completado.");

            //le pasamos al servicioCliente el objeto remoto del servidor en el registro RMI
            ServicioCliente servicioCliente = new ServicioCliente(servidor);
            //publica para l servidor servicioCliente?
            servicioCliente.mostrarLogin();

        } catch (IOException e) {
            System.out.println("Excepción ao conectar o cliente: " + e);
        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        }
    }


}
