package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import iscot.enums.*;
import iscot.events.RegistrationEvent;

public class ClientHandler implements Runnable {

    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Socket socket;
    private Server server;
    private int clientId;
    private Areas area;
    private Type type;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.clientId = server.getNextClientId();
    }

    private void serve() throws IOException, ClassNotFoundException {
        // TODO Auto-generated method stub
        Object obj = in.readObject();
        if (obj instanceof RegistrationEvent) {
            RegistrationEvent event = (RegistrationEvent) obj;
            if (event.getType() == null || event.getArea() == null) {
                System.err.println("Invalid registration event received.");
                return;
            }
            this.area = event.getArea();
            this.type = event.getType();
            server.registerClient(this);
        }else{
            System.err.println("Unexpected object received: " + obj.getClass().getName());
            return;
        }
        while (true){
            Object msg = in.readObject();
            server.handleEvent(this, msg);
        }
    }

    private synchronized void sendEvent(Object event) throws IOException {
        out.reset();
        out.writeObject(event);
        out.flush();
    }


    private void doConnections() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    @Override
    public void run() {
        try {
            doConnections();
            serve();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error handling client: " + e.getMessage());
        } finally{
            server.unregisterClient(this);
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.err.println("Error closing socket: " + e.getMessage());
            }
        }
    }


    public int getClientId() {
        return clientId;
    }


    public Areas getArea() {
        return area;
    }

    public Type getType() {
        return type;
    }

}
