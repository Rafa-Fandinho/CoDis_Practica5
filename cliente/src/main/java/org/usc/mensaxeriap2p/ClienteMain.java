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

//Encargado da inicialización do cliente
public class ClienteMain {

    static List<InfoUsuario> infoUsuarios = new ArrayList<>();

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
            RemotaServidor h = (RemotaServidor) Naming.lookup(registryURL);
            System.out.println("Lookup completado.");
            //ESTA LÓXICA DEBERÍA MOVERSE Á INTERFAZ GRÁFICA CANDO SE FAGA
            System.out.println("Introduce o teu nome de usuario:");
            String username = br.readLine();
            if (username == null || username.trim().isEmpty()) {
                System.out.println(" [x] O nome de usuario non pode estar baleiro.");
                return;
            }
            System.out.println("Introduce a túa contraseña:");
            String contrasenha = br.readLine();
            if (username == null || username.trim().isEmpty()) {
                System.out.println(" [x] A contraseña non pode estar baleira.");
                return;
            }
            CallbackServidor callbackServidor = new CallbackServidor();
            ServicioPeer servicioPeer = new ServicioPeer();
            infoUsuarios = h.login(username, contrasenha, callbackServidor, servicioPeer);

        } catch (IOException e) {
            System.out.println("Excepción ao conectar o cliente: " + e);
        } catch (NotBoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<InfoUsuario> getInfoUsuarios() {
        return infoUsuarios;
    }

    public static void setInfoUsuarios(List<InfoUsuario> infoUsuarios) {
        ClienteMain.infoUsuarios = infoUsuarios;
    }

    public void enviarMensaxe(String mensaxe){
        //Creo que para isto necesito as implementacións das interfaces como variables globais
        //pero nese caso, necesito crear un constructor ca excepción remota e é raro
    }

}
