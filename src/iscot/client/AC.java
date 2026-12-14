package iscot.client;

import iscot.client.gui.ACIcon;
import iscot.client.gui.ActionHistoryPanel;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.AreaTemperatureOrderEvent;
import iscot.events.AreaVentilationOrderEvent;
import java.awt.BorderLayout;
import java.io.IOException;
import java.net.UnknownHostException;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class AC {

    public static void main(String[] args) throws NumberFormatException, UnknownHostException, IOException, InterruptedException, ClassNotFoundException {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
        } else {
            Areas area = Areas.valueOf(args[2]);
            ClientConnection connection = new ClientConnection(args[0], Integer.parseInt(args[1]), area, Type.ACTUATOR);

            JFrame janela = new JFrame("Ar Condicionado em " + area);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel painel = new JPanel(new BorderLayout());
            ACIcon ac = new ACIcon();
            ActionHistoryPanel historico = new ActionHistoryPanel();

            painel.add(ac, BorderLayout.CENTER);
            painel.add(historico, BorderLayout.SOUTH);

            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.pack();
            janela.setMinimumSize(janela.getSize());
            janela.setVisible(true);

            connection.listen(obj -> {
                if (obj instanceof AreaTemperatureOrderEvent event) {
                    ac.setModo(event.getMode());
                    if (event.getMode() == AirConditioningMode.Desligado) {
                        historico.addAction("AC desligado");
                    } else {
                        historico.addAction("AC ligado (" + event.getMode() + ")");
                    }
                } else if (obj instanceof AreaVentilationOrderEvent event) {
                    if (event.getState()) {
                        if (ac.getModo() == AirConditioningMode.Desligado) {
                            ac.setModo(AirConditioningMode.Ventilação);
                            historico.addAction("AC ligado (Ventilação)");
                        }
                    } else {
                        if (ac.getModo() == AirConditioningMode.Ventilação) {
                            ac.setModo(AirConditioningMode.Desligado);
                            historico.addAction("AC desligado");
                        }
                    }
                }
            });
        }
    }
}
