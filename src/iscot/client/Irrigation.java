package iscot.client;

import iscot.client.gui.ActionHistoryPanel;
import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.AreaIrrigationOrderEvent;
import java.awt.BorderLayout;
import java.io.IOException;
import java.net.UnknownHostException;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class Irrigation {

    public static void main(String[] args) throws NumberFormatException, UnknownHostException, IOException, InterruptedException, ClassNotFoundException {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
        } else {
            Areas area = Areas.valueOf(args[2]);
            ClientConnection connection = new ClientConnection(args[0], Integer.parseInt(args[1]), area, Type.ACTUATOR);

            JFrame janela = new JFrame("Irrigação em " + area);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel painel = new JPanel(new BorderLayout());
            IrrigationIcon rega = new IrrigationIcon();
            ActionHistoryPanel historico = new ActionHistoryPanel();

            painel.add(rega, BorderLayout.CENTER);
            painel.add(historico, BorderLayout.SOUTH);

            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.pack();
            janela.setMinimumSize(janela.getSize());
            janela.setVisible(true);

            connection.listen(obj -> {
                if (obj instanceof AreaIrrigationOrderEvent event) {
                    rega.setAtivo(event.getState());
                    historico.addAction(event.getState() ? "Irrigação ligada" : "Irrigação desligada");
                }
            });
        }
    }
}
