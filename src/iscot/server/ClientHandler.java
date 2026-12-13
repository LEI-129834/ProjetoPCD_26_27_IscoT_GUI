package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {


    private Socket socket;
    private Server server;
    private int clientID;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private Areas area;
    private Type type;


    public ClientHandler(Socket socket, Server server){
        this.socket = socket;
        this.server = server;
        this.clientID = server.assignClientID();
    }

    

    public void serve() throws IOException,ClassNotFoundException{
        Object object = in.readObject();

        if( object instanceof RegistrationEvent){
            RegistrationEvent re = (RegistrationEvent) object;
            if( re.getType() == null || re.getArea() == null){
                System.err.println("[Erro]: Tipo ou Area e nulo");
                return;
            }
            this.area = re.getArea();
            this.type= re.getType();
            server.registerClient(this);

        } else{
            throw new ClassNotFoundException();
        }

        while (true) { 
            Object msg = in.readObject();
            server.handleEvent(this, msg);
        }
    }

    public void doConnections() throws IOException{
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized void sendEvent(Object event){
        try {
            out.reset();
            out.writeObject(event);
            out.flush();
        } catch (IOException ex) {
            System.err.println("Error sending event: " + ex.getMessage());
        }
    }

    @Override
    public void run(){
        try {
            doConnections();
            serve();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("o famigerado er:" + e.getMessage());
        } finally {
            server.unregisterClient(this);
            try{
                if(in != null) in.close();
                if(out != null) out.close();
                if(socket != null) socket.close();
            } catch(IOException e){
                System.err.println("erro ao feixar a tmada: " + e.getMessage());
            }
        }
    }

    public int getClientID(){
        return clientID;
    }

    public Areas getArea(){
        return area;
    }

    public Type getType(){
        return type;
    }
}
