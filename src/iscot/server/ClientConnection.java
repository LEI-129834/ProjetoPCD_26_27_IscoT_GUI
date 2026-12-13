package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.function.Consumer;

public class ClientConnection {

    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Socket socket;

    public ClientConnection(String IPString, int port, Areas area, Type type) throws IOException{
        socket = new Socket(InetAddress.getByName(IPString), port);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
        send(new RegistrationEvent(area, type));
    }

    private synchronized void send(Object event){
        try {
            out.reset();
            out.writeObject(event);
            out.flush();
        } catch (IOException ex) {
            System.err.println("Error sending event: " + ex.getMessage());
        }
    }

    public void close() throws IOException{
        in.close();
        out.close();
        socket.close();
    }

    public void listen(Consumer<Object> msg) throws IOException,ClassNotFoundException{
        try {
            while (true) { 
                Object obj = in.readObject();
                msg.accept(obj);
            }
        } finally {
            close();
        }
    }
}
