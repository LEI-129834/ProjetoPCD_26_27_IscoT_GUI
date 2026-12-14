package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.ReceptionConfirmationMessage;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

public class TopicQueue implements Runnable {

    private static final int WAIT_PERIOD = 5000;

    private final LinkedList<Event> queue;
    private final Server server;
    private final Areas area;
    private final Type type;

    private ModifiedCountdownLatch currentLatch;
    private Event currentEvent;
    private final Set<Integer> confirmedClients;

    public TopicQueue(Server server, Areas area, Type type) {
        this.server = server;
        this.area = area;
        this.type = type;
        this.queue = new LinkedList<>();
        this.confirmedClients = new HashSet<>();
    }

    public Areas getArea() {
        return area;
    }

    public Type getType() {
        return type;
    }

    public synchronized void publish(Event event) {
        queue.addLast(event);
        notifyAll();
    }

    private synchronized Event waitForHead() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();
        }
        return queue.peekFirst();
    }

    private synchronized void prepareDispatch(Event evento, ModifiedCountdownLatch latch) {
        this.currentEvent = evento;
        this.currentLatch = latch;
        this.confirmedClients.clear();
    }

    private synchronized void removeHead() {
        if (!queue.isEmpty()) {
            queue.removeFirst();
        }
        this.currentLatch = null;
        this.currentEvent = null;
        this.confirmedClients.clear();
    }

    public synchronized void confirmConsumption(int clientID, ReceptionConfirmationMessage confirmation) {
        if (currentLatch != null && currentEvent != null) {
            if (currentEvent.toString().equals(confirmation.getEvent())
                    && confirmedClients.add(clientID)) {
                currentLatch.countdown();
            }
        }
    }

    @Override
    public void run() {
        try {
            while (true) {
                Event evento = waitForHead();
                List<ClientHandler> subscritores = server.getDirectedClientList(area, type);

                if (!subscritores.isEmpty()) {
                    ModifiedCountdownLatch latch = new ModifiedCountdownLatch(subscritores.size());
                    prepareDispatch(evento, latch);

                    for (ClientHandler cliente : subscritores) {
                        cliente.sendEvent(evento);
                    }

                    latch.await(WAIT_PERIOD);
                }

                removeHead();
            }
        } catch (InterruptedException e) {
            System.err.println("Fila interrompida [" + area + " / " + type + "]: " + e.getMessage());
        }
    }
}
