package iscot.events;
import iscot.enums.Areas;
import iscot.enums.Type;

import java.io.Serializable;
import java.net.ServerSocket;
import java.sql.Time;

public abstract class Event implements Serializable{
    private final Areas area;
    private final Type type;

    protected Event(Areas area, Type type) {
        this.area = area;
        this.type = type;
    }

    public Areas getArea() {
        return area;
    }

    public Type getType() {
        return type;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + " [area=" + area + ", type=" + type + "]";
    }
}