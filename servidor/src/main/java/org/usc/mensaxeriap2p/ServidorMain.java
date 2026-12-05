package org.usc.mensaxeriap2p;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

//Arranque do servidor, creación do rexistro RMI e publicación do servizo
public class ServidorMain {



    public static void main(String args[]) throws IOException {
        InputStreamReader is = new InputStreamReader(System.in);
        BufferedReader br = new BufferedReader(is);
        String portNum, registryURL;
        try{
            System.out.println("Introduce a dirección IP ou hostname para a publicación do servizo RMI:");
            String hostName = br.readLine();
            if (hostName == null || hostName.trim().isEmpty()) {
                System.out.println(" [x] O host non pode estar baleiro.");
                return;
            }
            System.out.println("Introduce o porto para o rexistro RMI:");
            portNum = (br.readLine()).trim();
            ServicioServidor exportedObj = new ServicioServidor();
            int RMIPortNum = Integer.parseInt(portNum);
            startRegistry(RMIPortNum);
            registryURL = "rmi://" + hostName + ":" + portNum + "/Mensaxeria";
            Naming.rebind(registryURL, exportedObj);
            System.out.println
                    ("Servidor rexistrado.  O rexistro contén:");
            // list names currently in the registry
            listRegistry(registryURL);
            System.out.println(" O servidor está listo.");
        }// end try
        catch (IOException re) {
            System.out.println("Excepción na inicialización do servidor: " + re);
        } // end catch

    } // end main

    // This method starts a RMI registry on the local host, if it
    // does not already exist at the specified port number.
    private static void startRegistry(int RMIPortNum)
            throws RemoteException{
        try {
            Registry registry = LocateRegistry.getRegistry(RMIPortNum);
            registry.list( );  // This call will throw an exception
            // if the registry does not already exist
        }
        catch (RemoteException e) {
            // No valid registry at that port.
            System.out.println
                    ("RMI registry cannot be located at port "
                            + RMIPortNum);
            Registry registry =
                    LocateRegistry.createRegistry(RMIPortNum);
            System.out.println(
                    "RMI registry created at port " + RMIPortNum);
        }
    } // end startRegistry

    // This method lists the names registered with a Registry object
    private static void listRegistry(String registryURL)
            throws RemoteException, MalformedURLException {
        System.out.println("Registry " + registryURL + " contains: ");
        String [ ] names = Naming.list(registryURL);
        for (int i=0; i < names.length; i++)
            System.out.println(names[i]);
    } //end listRegistry
}

