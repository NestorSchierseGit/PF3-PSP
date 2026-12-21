package com.netmonitor.server;

import java.net.InetAddress;

public class ClientInfo {
    private InetAddress address;
    private int udpPort;

    public ClientInfo(InetAddress address, int udpPort){
        this.address = address;
        this.udpPort = udpPort;
    }

    public InetAddress getAddress(){
        return address;
    }

    public int getUdpPort(){
        return udpPort;
    }
}
