package ecosystem.gui;

import ecosystem.core.SimulationLogObserver;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Displays simulation log messages in the GUI.
 */
public class LogPanel extends JPanel implements SimulationLogObserver {

    private final JTextArea logArea;

    /**
     * Creates a new LogPanel instance.
     */
    public LogPanel() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 90));
        setBorder(new EmptyBorder(4, 8, 4, 8));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));

        add(new JScrollPane(logArea), BorderLayout.CENTER);
    }

    /**
     * Adds a log message to the panel.
     * @param message value used by this operation
     */
    @Override
    public void onLogMessage(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    /**
     * Clears the environment.
     */
    public void clear() {
        logArea.setText("");
    }
}
