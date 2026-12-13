package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.function.Consumer;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent;

public class ClientConnection {
    
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ClientConnection(String host, int PORT, Areas area, Type type) throws IOException {
        this.socket = new Socket(InetAddress.getByName(host), PORT);
        this.out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        this.in = new ObjectInputStream(socket.getInputStream());

        send(new RegistrationEvent(area, type));
    }

    private synchronized void send(Object event) throws IOException {
        try {
            out.reset();
            out.writeObject(event);
            out.flush();
        } catch (IOException e) {
            System.err.println("Error sending registration event: " + e.getMessage());
        }
    }

    public void close() throws IOException {
        in.close();
        out.close();
        socket.close();
    }

    public void listen(Consumer<Object> onMessage) throws IOException, ClassNotFoundException {
        try{
            while(true){
                Object obj = in.readObject();
                onMessage.accept(obj);
            }
        } finally {
            close();
        }
    }
}
