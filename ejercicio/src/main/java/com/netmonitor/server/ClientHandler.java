
package com.netmonitor.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalTime;

public class ClientHandler implements Runnable {

    private Socket socket;
    private ClientRegistry registry;
    private UdpBroadcaster broadcaster;
    private TcpServer server;

    private ClientInfo clientInfo;

    public ClientHandler(Socket socket,
            ClientRegistry registry,
            UdpBroadcaster broadcaster,
            TcpServer server) {

        this.socket = socket;
        this.registry = registry;
        this.broadcaster = broadcaster;
        this.server = server;
    }

    @Override
    public void run() {

        try {

            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));

            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(),
                    true);

            // HANDSHAKE: recibir puerto UDP del cliente
            String registro = entrada.readLine();

            if (registro == null || !registro.startsWith("UDPPORT ")) {
                salida.println("ERROR|Registro UDP incorrecto");
                return;
            }

            int portUdp;

            try {
                portUdp = Integer.parseInt(registro.substring(8).trim());

                if (portUdp < 1 || portUdp > 65535) {
                    salida.println("ERROR|Puerto UDP incorrecto");
                    return;
                }

            } catch (NumberFormatException e) {
                salida.println("ERROR|Puerto UDP incorrecto");
                return;
            }

            // Crear y registrar cliente
            clientInfo = new ClientInfo(
                    socket.getInetAddress(),
                    portUdp);

            registry.registrarClient(clientInfo);

            System.out.println("Cliente registrado: "
                    + socket.getInetAddress());

            // Notificaciones de alta
            broadcaster.enviarNotificacion(
                    "NEW_CLIENT|" + socket.getInetAddress()
                            + " se ha conectado");

            broadcaster.enviarNotificacion(
                    "TOTAL|Actualmente hay "
                            + registry.getTotalClients()
                            + " clientes conectados");

            // BUCLE DE COMANDOS TCP
            String comando;

            while ((comando = entrada.readLine()) != null) {

                System.out.println("Comando recibido: " + comando);

                if (comando.equals("TIME")) {

                    salida.println(LocalTime.now());

                } else if (comando.startsWith("ECHO ")) {

                    String texto = comando.substring(5);

                    salida.println("OK");

                    broadcaster.enviarNotificacion(
                            "MSG|" + socket.getInetAddress()
                                    + ": " + texto);

                } else if (comando.equals("COUNT")) {

                    salida.println(
                            "CLIENTS|" + registry.getTotalClients());

                } else if (comando.equals("BYE")) {

                    salida.println("BYE");
                    break;

                } else if (comando.equals("SHUTDOWN")) {

                    if (socket.getInetAddress().isLoopbackAddress()) {

                        broadcaster.enviarNotificacion(
                                "SERVER_DOWN|El servidor se apaga");

                        salida.println("OK|Servidor apagandose");

                        server.shutdown();

                        break;

                    } else {

                        salida.println("ERROR|Permiso denegado");
                    }

                } else {

                    salida.println("ERROR|Comando desconocido");
                }
            }

        } catch (IOException e) {

            System.out.println("Cliente desconectado inesperadamente: "
                    + socket.getInetAddress());

        } finally {

            // ELIMINAR CLIENTE DEL REGISTRO
            if (clientInfo != null) {

                registry.eliminarClient(clientInfo);

                broadcaster.enviarNotificacion(
                        "CLIENT_LEFT|" + socket.getInetAddress()
                                + " se ha desconectado");

                broadcaster.enviarNotificacion(
                        "TOTAL|Actualmente hay "
                                + registry.getTotalClients()
                                + " clientes conectados");
            }

            try {
                socket.close();
            } catch (IOException e) {
                System.out.println("Error cerrando conexion TCP.");
            }

            System.out.println("Sesion finalizada.");
        }
    }
}
