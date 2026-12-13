package iscot.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
    private static final int DEFAULT_PORT = 9000;

    private int nextClientId;
    private int SERVER_PORT;
    private final List<ClientHandler> clients;

    public Server(int SERVER_PORT) {
            this.SERVER_PORT = SERVER_PORT;
            this.nextClientId = 1;
            this.clients = new ArrayList<>();
    }

    private void startServer() throws IOException{

        ServerSocket serverSocket = new ServerSocket(SERVER_PORT);
        try{
            while(true){
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket, this);
                new Thread(clientHandler).start();
            }
        }finally{
            serverSocket.close();
        }
    }

    public synchronized int getNextClientId() {
        return nextClientId++;
    }

    public void registerClient(ClientHandler clientHandler) {
        clients.add(clientHandler);
        System.out.println("Client registered: ID=" + clientHandler.getClientId() + ", Area=" + clientHandler.getArea() + ", Type=" + clientHandler.getState());
        throw new UnsupportedOperationException("Unimplemented method 'registerClient'");
    }
    public void unregisterClient(ClientHandler clientHandler) {
        clients.remove(clientHandler);
        System.out.println("Client unregistered: ID=" + clientHandler.getClientId());
        throw new UnsupportedOperationException("Unimplemented method 'unregisterClient'");
    }

    
    public static void main(String[] args) throws IOException {
        int PORT;
        if (args.length > 0) {
            PORT = Integer.parseInt(args[0]);
        } else {
            PORT = DEFAULT_PORT;
        }
        try {
            Server server = new Server(PORT);
            server.startServer();
        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
        }
    }

    public void handleEvent(ClientHandler clientHandler, Object msg) {
        System.out.println("Received message from client ID=" + clientHandler.getClientId() + ": " + msg);
        throw new UnsupportedOperationException("Unimplemented method 'handleEvent'");
    }

    
}
