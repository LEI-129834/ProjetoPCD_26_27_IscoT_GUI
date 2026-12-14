package iscot.events;

import java.io.Serializable;

public class ReceptionConfirmationMessage implements Serializable {

    private final Event originalEvent;
    private final String event;
    private final String deviceId;
    private final String status;

    public ReceptionConfirmationMessage(Event originalEvent, String deviceId, String status) {
        this.originalEvent = originalEvent;
        this.event = originalEvent != null ? originalEvent.toString() : "desconhecido";
        this.deviceId = deviceId;
        this.status = status;
    }

    public Event getOriginalEvent() {
        return originalEvent;
    }

    public String getEvent() {
        return event;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "{\n"
                + "  event: \"" + event + "\",\n"
                + "  deviceId: \"" + deviceId + "\",\n"
                + "  status: \"" + status + "\"\n"
                + "}";
    }
}
