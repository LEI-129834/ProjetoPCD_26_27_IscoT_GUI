package iscot.client;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.GroundMoistureSensorEvent;
import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JPanel;

public class GroundMoistureSensor {

	/**
	 * 
	 * @param server address and port
	 * @param roomName: string
	 * @throws IOException 
	 * @throws UnknownHostException 
	 * @throws NumberFormatException 
	 * @throws InterruptedException 
	 */
	public static void main(String[] args) throws NumberFormatException, InterruptedException, IOException {
		if(args.length!=3) {
			System.err.println("Invalid arguments!");
		}
		else {
			// TODO register with the server && TODO connect to the server
			Areas area=Areas.valueOf(args[2]);
			ClientConnection connection = new ClientConnection(args[0], Integer.parseInt(args[1]), area, Type.SENSOR);
			

			JFrame janela = new JFrame("Humidade do solo em "+area);
			janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

			
			// Criar os componentes gráficos
			JPanel painel=new JPanel();
			painel.setLayout(new BorderLayout());
			SensorControl sensorControl= new SensorControl( "☀", "Humidade do solo - "+area, "%",
				    0, 100, 1, 50,
				    valor -> {
				    	// TODO handle change in sensor
				    	GroundMoistureSensorEvent event = new GroundMoistureSensorEvent(area, valor);
						System.out.print(event);
						connection.send(event);
				    });
			painel.add(sensorControl,BorderLayout.CENTER);
			janela.setContentPane(painel);
			janela.setLocation(600, 400);
			janela.setMinimumSize(janela.getSize());
			janela.pack();
			janela.setVisible(true);
			
		}
	}

}
