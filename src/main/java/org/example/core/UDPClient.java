package org.example.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Scanner;

public class UDPClient {
    private static final int UDP_SERVER_PORT = 2000;
    private static final int UDP_CLIENT_PORT = 2001;
    private static final int TIMEOUT = 1000;
    private static final int BUFSIZE = 256;
    private static final String PROMPT = "> ";
    private static final Logger logger = LoggerFactory.getLogger(UDPClient.class);
    private static DatagramSocket socket;
    private static final Scanner scanner = new Scanner(System.in);

    private static void init() {
        try {
            socket = new DatagramSocket(UDP_CLIENT_PORT);
            socket.setSoTimeout(TIMEOUT);

            while (true){
                System.out.print(PROMPT);
                String line = scanner.next();
                sendRequest(line);
                DatagramPacket receivedPacket = new DatagramPacket(new byte[BUFSIZE], BUFSIZE);
                boolean timeout = false;
                try {
                    socket.receive(receivedPacket);
                } catch (InterruptedIOException e){
                    timeout = true;
                }

                if(!timeout){
                    String message = new String(receivedPacket.getData(), 0, receivedPacket.getLength());
                    System.out.println("Messaged Received: " + message.trim());
                }  else {
                    logger.error("Packet lost");
                }

            }

        } catch (Exception e) {
            logger.error("UDP Client error", e);
        }
    }

    private static void sendRequest(String line) throws IOException {
        InetAddress remoteAddr = InetAddress.getByName("192.168.1.12");
        byte[] bytes = line.getBytes();
        DatagramPacket packet = new DatagramPacket(bytes, bytes.length, remoteAddr, UDP_SERVER_PORT);
        socket.send(packet);
    }

    public static void start() {
        logger.info("Starting UDP client");
        init();
    }
}
