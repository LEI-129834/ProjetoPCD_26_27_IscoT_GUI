package iscot.client;

import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.*;

public class Decider {
    
    public static void main(String[] args){
        if(args.length!=3){
            System.err.println("Invalid arguments!");
            return;
        }

        Areas area = Areas.valueOf(args[2]);
        ClientConnection connection;
        try {
            connection = new ClientConnection(args[0], Integer.parseInt(args[1]), area, Type.DECIDER);
        } catch (Exception e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return;
        }

        System.out.println("Decider ligado na área: " + area);

        try{
            connection.listen(obj -> {
                if (obj instanceof GroundMoistureSensorEvent moistureEvent) {
                    boolean turnOn = moistureEvent.getValue() < 30;
                    connection.send(new AreaIrrigationOrderEvent(area, turnOn));
                }
                else if (obj instanceof HumiditySensorEvent humidityEvent) {
                    boolean turnOn = humidityEvent.getValue() > 50;
                    connection.send(new AreaVentilationOrderEvent(area, turnOn));
                }
                else if (obj instanceof LightSensorEvent lightEvent) {
                    boolean turnOn = lightEvent.getValue() < 350;
                    connection.send(new AreaIrrigationOrderEvent(area, turnOn));
                }
                else if (obj instanceof TemperatureSensorEvent tempEvent){
                    AirConditioningMode modoAC;
                    if(tempEvent.getValue() > 25) modoAC = AirConditioningMode.Frio;
                    else if(tempEvent.getValue() < 18) modoAC = AirConditioningMode.Aquecimento;
                    else modoAC = AirConditioningMode.Desligado;
                    connection.send(new AreaTemperatureOrderEvent(area, modoAC));
                }
            });
        }catch(Exception e){
            System.err.println("Decider desligado: " + e.getMessage());
        }
    }
}
