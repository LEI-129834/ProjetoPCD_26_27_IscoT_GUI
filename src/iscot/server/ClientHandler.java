package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Server server;
    private final int clientID;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Areas area;
    private Type type;
    private boolean registered;

    public ClientHandler(Socket socket, Server server) {
        this.socket = socket;
        this.server = server;
        this.clientID = server.assignClientID();
        this.registered = false;
    }

    private boolean isValidType(Type t) {
        return t == Type.SENSOR || t == Type.DECIDER || t == Type.ACTUATOR;
    }

    public void serve() throws IOException, ClassNotFoundException {
        Object object = in.readObject();

        if (object instanceof RegistrationEvent re) {
            if (re.getType() == null || re.getArea() == null || !isValidType(re.getType())) {
                System.err.println("[Erro]: Ligação recusada — Tipo ou Área inválidos: " + re);
                return;
            }
            this.area = re.getArea();
            this.type = re.getType();
            server.registerClient(this);
            this.registered = true;
            sendEvent(Integer.valueOf(this.clientID));
        } else {
            System.err.println("[Erro]: Ligação recusada — esperado RegistrationEvent.");
            return;
        }

        while (true) {
            Object msg = in.readObject();
            server.handleEvent(this, msg);
        }
    }

    public void doConnections() throws IOException {
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized void sendEvent(Object event) {
        try {
            out.reset();
            out.writeObject(event);
            out.flush();
        } catch (IOException ex) {
            System.err.println("Erro ao enviar evento para " + this + ": " + ex.getMessage());
        }
    }

    @Override
    public void run() {
        try {
            doConnections();
            serve();
        } catch (EOFException e) {
            System.out.println("Cliente desligou-se: " + this);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ligação encerrada (" + this + "): " + e.getMessage());
        } finally {
            if (registered) {
                server.unregisterClient(this);
            }
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                if (socket != null) socket.close();
            } catch (IOException e) {
                System.err.println("Erro ao fechar socket: " + e.getMessage());
            }
        }
    }

    public int getClientID() {
        return clientID;
    }

    public Areas getArea() {
        return area;
    }

    public Type getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Client[ID=" + clientID + ", area=" + area + ", type=" + type + "]";
    }
}
