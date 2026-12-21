
package com.netmonitor.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class UdpBroadcaster {

    private DatagramSocket socket;

    private ClientRegistry registry;

    public UdpBroadcaster(ClientRegistry registry) throws IOException {
        this.registry = registry;
        this.socket = new DatagramSocket(6000);
    }

    public synchronized void enviarNotificacion(String mensaje) {

        List<ClientInfo> clients = registry.obtenirCopiaClients();

        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

        for (ClientInfo client : clients) {

            try {
                DatagramPacket packet = new DatagramPacket(
                        datos,
                        datos.length,
                        client.getAddress(),
                        client.getUdpPort()
                );

                socket.send(packet);

            } catch (IOException e) {
                System.out.println("Error enviando UDP a "
                        + client.getAddress() + ": " + e.getMessage());
            }
        }
    }

    public void cerrarSocket() {
        socket.close();
    }
}
