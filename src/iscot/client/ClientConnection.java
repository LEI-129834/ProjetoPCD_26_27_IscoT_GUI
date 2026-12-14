package iscot.client;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.ReceptionConfirmationMessage;
import iscot.events.RegistrationEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.function.Consumer;

public class ClientConnection {

    private final ObjectInputStream in;
    private final ObjectOutputStream out;
    private final Socket socket;
    private final int clientID;

    public ClientConnection(String IPString, int port, Areas area, Type type) throws IOException {
        socket = new Socket(InetAddress.getByName(IPString), port);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
        send(new RegistrationEvent(area, type));

        try {
            Object response = in.readObject();
            if (response instanceof Integer id) {
                this.clientID = id;
            } else {
                close();
                throw new IOException("Registo recusado pelo servidor.");
            }
        } catch (ClassNotFoundException e) {
            close();
            throw new IOException("Resposta inválida no registo: " + e.getMessage(), e);
        }
    }

    public int getClientID() {
        return clientID;
    }

    public synchronized void send(Object event) {
        try {
            out.reset();
            out.writeObject(event);
            out.flush();
        } catch (IOException ex) {
            System.err.println("Error sending event: " + ex.getMessage());
        }
    }

    public void close() throws IOException {
        in.close();
        out.close();
        socket.close();
    }

    public void listen(Consumer<Object> msg) throws IOException, ClassNotFoundException {
        try {
            while (true) {
                Object obj = in.readObject();
                String status = "OK";
                try {
                    msg.accept(obj);
                } catch (RuntimeException ex) {
                    status = "NOK";
                    System.err.println("Erro ao processar evento: " + ex.getMessage());
                }
                if (obj instanceof Event ev) {
                    send(new ReceptionConfirmationMessage(ev, String.valueOf(clientID), status));
                }
            }
        } finally {
            close();
        }
    }
}
