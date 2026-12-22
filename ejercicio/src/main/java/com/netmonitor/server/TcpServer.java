
package com.netmonitor.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TcpServer {

    private ServerSocket serverSocket;
    private ExecutorService pool;
    private ClientRegistry registry;
    private UdpBroadcaster broadcaster;

    private volatile boolean running = true;

    public TcpServer() throws IOException {
        registry = new ClientRegistry();
        broadcaster = new UdpBroadcaster(registry);
        pool = Executors.newCachedThreadPool();
        serverSocket = new ServerSocket(5000);
    }

    public void start() {

        System.out.println("Servidor NetMonitor iniciado en el puerto 5000.");

        while (running) {

            try {
                Socket socket = serverSocket.accept();

                ClientHandler handler = new ClientHandler(
                        socket,
                        registry,
                        broadcaster,
                        this);

                pool.execute(handler);

            } catch (IOException e) {

                if (running) {
                    System.out.println("Error aceptando clientes: "
                            + e.getMessage());
                }
            }
        }

        pool.shutdown();

        try {
            if (!pool.awaitTermination(10,
                    java.util.concurrent.TimeUnit.SECONDS)) {

                pool.shutdownNow();
            }

        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }

        broadcaster.cerrarSocket();

        System.out.println("Servidor detenido.");
    }

    public void shutdown() {

        running = false;

        try {
            serverSocket.close();
        } catch (IOException e) {
            System.out.println("Error cerrando ServerSocket.");
        }
    }

    public static void main(String[] args) {

        try {
            TcpServer servidor = new TcpServer();
            servidor.start();

        } catch (IOException e) {
            System.out.println("No se pudo iniciar el servidor: "
                    + e.getMessage());
        }
    }
}
