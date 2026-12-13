package iscot.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;

public class Server {
    private static final int DEFAULT_PORT = 9000;


    private int nextClientID;
    private final List<ClientHandler> clientList;
    private int port;

    public Server(int port){
        this.nextClientID = 1;
        this.clientList = new ArrayList<ClientHandler>();
        this.port = port >= 0? port: DEFAULT_PORT;
    }

    public synchronized int assignClientID(){
        return nextClientID++;
    }

    public void start() throws IOException{
        ServerSocket serverSocket = new ServerSocket(port);
        try {
            while (true) { 
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket, this);
                new Thread(clientHandler).start();
            }
        } finally {
            serverSocket.close();
        }
    }

    

    public void handleEvent(ClientHandler clientHandler, Object msg) {
        System.out.println("Received message from client ID=" + clientHandler.getClientID() + ": " + msg);

        List<ClientHandler> clientes;
        synchronized (this) {
            clientes = new ArrayList<>(clientList);
        }

        if(msg instanceof SensorEvent sensorEvent){
            for(ClientHandler cliente: clientes){
                if(cliente.getArea() == sensorEvent.getArea() && cliente.getType() == Type.DECIDER){
                    cliente.sendEvent(sensorEvent);
                }
            }
        }
        if(msg instanceof HighLevelOrderEvent highLevelOrderEvent){
            for(ClientHandler cliente: clientes){
                if(cliente.getArea() == highLevelOrderEvent.getArea() && cliente.getType() == Type.ACTUATOR){
                    cliente.sendEvent(highLevelOrderEvent);
                }
            }
        }
    }

    public synchronized void registerClient(ClientHandler clientHandler){
        clientList.add(clientHandler);
        System.out.println("O cliente:" + clientHandler + " foi adicionado.");
    }

    public synchronized void unregisterClient(ClientHandler clientHandler){
        clientList.remove(clientHandler);
        System.out.println("O cliente:" + clientHandler + " foi removido.");
    }



    public static void main(String[] args) {
       
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        try {
            Server sirvidor = new Server(port);
            sirvidor.start();
        } catch (Exception e) {
            System.err.println("Deu um er:" + e.getMessage());
        }


        
    }
}
