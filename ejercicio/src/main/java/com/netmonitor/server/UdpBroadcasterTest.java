
package com.netmonitor.server;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class UdpBroadcasterTest {

    public static void main(String[] args) {

        try {
            ClientRegistry registry = new ClientRegistry();
            DatagramSocket socketCliente = new DatagramSocket();
            int puertoUdp = socketCliente.getLocalPort();

            ClientInfo client = new ClientInfo(
                    InetAddress.getByName("127.0.0.1"),
                    puertoUdp
            );

            registry.registrarClient(client);

            UdpBroadcaster broadcaster = new UdpBroadcaster(registry);

            System.out.println("Cliente registrado.");
            System.out.println("Puerto UDP del cliente: " + puertoUdp);

            broadcaster.enviarNotificacion("TEST|Hola desde el servidor");

            byte[] buffer = new byte[1024];

            DatagramPacket packet = new DatagramPacket(
                    buffer,
                    buffer.length
            );

            socketCliente.receive(packet);

            String mensaje = new String(
                    packet.getData(),
                    0,
                    packet.getLength(),
                    StandardCharsets.UTF_8
            );

            System.out.println("Mensaje recibido: " + mensaje);
            
            socketCliente.close();
            broadcaster.cerrarSocket();

        } catch (Exception e) {
            System.out.println("Error en la prueba UDP: " + e.getMessage());
        }
    }
}
