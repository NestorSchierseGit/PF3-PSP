package com.netmonitor.server;

import java.util.ArrayList;
import java.util.List;

public class ClientRegistry {
    private List<ClientInfo> clients = new ArrayList<>();

    public synchronized void registrarClient(ClientInfo client){
        clients.add(client);
    }

    public synchronized void eliminarClient(ClientInfo client) {
        clients.remove(client);
    }

    public synchronized int getTotalClients() {
        return clients.size();
    }

    public synchronized List<ClientInfo> obtenirCopiaClients() {
        return new ArrayList<>(clients);
    }
}
