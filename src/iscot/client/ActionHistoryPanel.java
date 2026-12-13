package iscot.client;

import java.awt.BorderLayout;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

public class ActionHistoryPanel extends JPanel{
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final JTextArea textArea;

    public ActionHistoryPanel() {
        super(new BorderLayout());
        setBorder(javax.swing.BorderFactory.createTitledBorder("Action History"));

        textArea = new JTextArea();
        textArea.setEditable(false);

        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new java.awt.Dimension(400, 200));
        add(scrollPane, BorderLayout.CENTER);
    }

    public void addAction(String action) {
        String timestamp = action + " - " + LocalTime.now().format(FORMATTER);
        SwingUtilities.invokeLater(() -> {
            textArea.append(timestamp + "\n");
        });
    }
}
