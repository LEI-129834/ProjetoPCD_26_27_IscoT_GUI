package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.HighLevelOrderEvent;
import iscot.events.ReceptionConfirmationMessage;
import iscot.events.SensorEvent;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {
    private static final int DEFAULT_PORT = 9000;

    private int nextClientID;
    private final List<ClientHandler> clientList;
    private final List<TopicQueue> topicQueues;
    private final int port;

    public Server(int port) {
        this.nextClientID = 1;
        this.clientList = new ArrayList<>();
        this.topicQueues = new ArrayList<>();

        for (Areas area : Areas.values()) {
            topicQueues.add(new TopicQueue(this, area, Type.DECIDER));
            topicQueues.add(new TopicQueue(this, area, Type.ACTUATOR));
        }

        this.port = port >= 0 ? port : DEFAULT_PORT;
    }

    public synchronized int assignClientID() {
        return nextClientID++;
    }

    public void start() throws IOException {
        for (TopicQueue queue : topicQueues) {
            Thread queueThread = new Thread(queue, "TopicQueue-" + queue.getArea() + "-" + queue.getType());
            queueThread.setDaemon(true);
            queueThread.start();
        }

        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Servidor IscoT iniciado no porto " + port);
        try {
            while (true) {
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket, this);
                new Thread(clientHandler, "ClientHandler-" + clientHandler.getClientID()).start();
            }
        } finally {
            serverSocket.close();
        }
    }

    public void handleEvent(ClientHandler clientHandler, Object msg) {
        System.out.println("Received message from client ID=" + clientHandler.getClientID() + ": " + msg);

        if (msg instanceof SensorEvent sensorEvent) {
            TopicQueue queue = getTopicQueue(sensorEvent.getArea(), Type.DECIDER);
            if (queue != null) {
                queue.publish(sensorEvent);
            }
        } else if (msg instanceof HighLevelOrderEvent highLevelOrderEvent) {
            TopicQueue queue = getTopicQueue(highLevelOrderEvent.getArea(), Type.ACTUATOR);
            if (queue != null) {
                queue.publish(highLevelOrderEvent);
            }
        } else if (msg instanceof ReceptionConfirmationMessage confirmation) {
            TopicQueue queue = getTopicQueue(clientHandler.getArea(), clientHandler.getType());
            if (queue != null) {
                queue.confirmConsumption(clientHandler.getClientID(), confirmation);
            }
        }
    }

    public synchronized void registerClient(ClientHandler clientHandler) {
        clientList.add(clientHandler);
        System.out.println("O cliente " + clientHandler + " foi adicionado.");
    }

    public synchronized void unregisterClient(ClientHandler clientHandler) {
        clientList.remove(clientHandler);
        System.out.println("O cliente " + clientHandler + " foi removido.");
    }

    public synchronized List<ClientHandler> getDirectedClientList(Areas area, Type type) {
        return clientList.stream()
                .filter(ch -> ch.getArea() == area && ch.getType() == type)
                .toList();
    }

    private TopicQueue getTopicQueue(Areas area, Type subscriberType) {
        for (TopicQueue q : topicQueues) {
            if (q.getArea() == area && q.getType() == subscriberType) {
                return q;
            }
        }
        return null;
    }

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        try {
            Server servidor = new Server(port);
            servidor.start();
        } catch (Exception e) {
            System.err.println("Erro no servidor: " + e.getMessage());
        }
    }
}
