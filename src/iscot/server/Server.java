package iscot.server;

import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private int nextClientId = 1;
    private static int SERVER_PORT;

    public synchronized int getNextClientId() {
        return nextClientId++;
    }

    public static void main(String[] args) {
        if (args.length == 0) {
            SERVER_PORT = 9000;
        } else {
            SERVER_PORT = Integer.parseInt(args[0]);
        }
        
        ServerSocket serverSocket = new ServerSocket(SERVER_PORT);
        while(true){
            
            Socket socket = serverSocket.accept();
            ClientHandler clientHandler = new ClientHandler(socket, getNextClientId());
            new Thread(clientHandler).start();

        }


    }
}
