
package com.netmonitor.client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.DatagramSocket;
import java.net.Socket;
import java.util.Scanner;

public class TcpClient {

    public static void main(String[] args) {

        Socket socketTcp = null;
        DatagramSocket socketUdp = null;

        try {
            socketTcp = new Socket("127.0.0.1", 5000);
            socketUdp = new DatagramSocket();

            System.out.println("TCP conectado: " + socketTcp.isConnected());
            System.out.println("Puerto TCP local: " + socketTcp.getLocalPort());

            System.out.println("UDP abierto: " + !socketUdp.isClosed());
            System.out.println("Puerto UDP local: " + socketUdp.getLocalPort());

            int puertoUdp = socketUdp.getLocalPort();

            PrintWriter salida = new PrintWriter(
                    socketTcp.getOutputStream(),
                    true);

            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socketTcp.getInputStream()));

            salida.println("UDPPORT " + puertoUdp);

            System.out.println("Conectado al servidor.");
            System.out.println("Puerto UDP: " + puertoUdp);

            Thread hiloUdp = new Thread(
                    new UdpNotificationListener(socketUdp));

            hiloUdp.start();

            Scanner scanner = new Scanner(System.in);

            boolean conectado = true;

            while (conectado) {
                System.out.println("\n===== NETMONITOR =====");
                System.out.println("1. TIME");
                System.out.println("2. ECHO");
                System.out.println("3. COUNT");
                System.out.println("4. BYE");
                System.out.println("5. SHUTDOWN");
                System.out.print("Selecciona una opcion: ");

                String opcion = scanner.nextLine();

                switch (opcion) {
                    case "1":
                        salida.println("TIME");
                        System.out.println("Servidor: " + entrada.readLine());
                        break;

                    case "2":
                        System.out.print("Introduce un mensaje: ");
                        String mensaje = scanner.nextLine();

                        salida.println("ECHO " + mensaje);
                        System.out.println("Servidor: " + entrada.readLine());
                        break;

                    case "3":
                        salida.println("COUNT");
                        System.out.println("Servidor: " + entrada.readLine());
                        break;

                    case "4":
                        salida.println("BYE");
                        System.out.println("Servidor: " + entrada.readLine());
                        conectado = false;
                        break;

                    case "5":
                        salida.println("SHUTDOWN");
                        System.out.println("Servidor: " + entrada.readLine());
                        conectado = false;
                        break;

                    default:
                        System.out.println("Opcion no valida.");
                }
            }

        } catch (Exception e) {
            System.out.println("Error en el cliente: " + e.getMessage());

        } finally {
            try {
                if (socketTcp != null) {
                    socketTcp.close();
                }
            } catch (Exception e) {
                System.out.println("Error cerrando TCP.");
            }

            if (socketUdp != null) {
                socketUdp.close();
            }

            System.out.println("Cliente desconectado.");
        }
    }
}
