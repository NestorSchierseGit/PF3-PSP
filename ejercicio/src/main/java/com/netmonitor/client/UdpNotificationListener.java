
package com.netmonitor.client;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class UdpNotificationListener implements Runnable {

    private DatagramSocket socketUdp;

    public UdpNotificationListener(DatagramSocket socketUdp) {
        this.socketUdp = socketUdp;
    }

    @Override
    public void run() {

        byte[] buffer = new byte[1024];

        while (!socketUdp.isClosed()) {

            try {
                DatagramPacket packet = new DatagramPacket(
                        buffer,
                        buffer.length
                );

                socketUdp.receive(packet);

                String mensaje = new String(
                        packet.getData(),
                        0,
                        packet.getLength(),
                        StandardCharsets.UTF_8
                );

                System.out.println("\n[ALERTA UDP] " + mensaje);

            } catch (SocketException e) {

                if (socketUdp.isClosed()) {
                    System.out.println("Listener UDP finalizado.");
                    break;
                }

                System.out.println("Error en el socket UDP: " + e.getMessage());

            } catch (Exception e) {
                System.out.println("Error recibiendo UDP: " + e.getMessage());
            }
        }
    }
}
