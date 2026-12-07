package ecosystem.gui;

import ecosystem.controller.SimulationController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application window for the ecosystem GUI.
 */
public class MainFrame extends JFrame {

    private final SimulationController controller;
    private final EnvironmentPanel environmentPanel;
    private final EntityInfoPanel entityInfoPanel;
    private final StatisticsPanel statisticsPanel;
    private final LogPanel logPanel;

    /**
     * Creates a new MainFrame instance.
     * @param controller value used by this operation
     */
    public MainFrame(SimulationController controller) {
        this.controller = controller;

        ToolTipManager.sharedInstance().setInitialDelay(100);
        ToolTipManager.sharedInstance().setDismissDelay(5000);

        setTitle("Ecosystem Simulation");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        entityInfoPanel = new EntityInfoPanel(controller);
        statisticsPanel = new StatisticsPanel(controller);
        logPanel = new LogPanel();

        environmentPanel = new EnvironmentPanel(
                controller.getEnvironment(),
                entityInfoPanel
        );

        JPanel eastWrapper = new JPanel(new BorderLayout());
        eastWrapper.add(entityInfoPanel, BorderLayout.NORTH);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(statisticsPanel, BorderLayout.NORTH);
        bottomPanel.add(logPanel, BorderLayout.CENTER);

        add(createTopPanel(), BorderLayout.NORTH);
        add(environmentPanel, BorderLayout.CENTER);
        add(eastWrapper, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        controller.getEnvironment().addObserver(environmentPanel);
        controller.getEnvironment().addObserver(statisticsPanel);
        controller.getLogger().addObserver(logPanel);

        addWindowListener(new WindowAdapter() {
            /**
             * Stops the simulation before the window closes.
             * @param e value used by this operation
             */
            @Override
            public void windowClosing(WindowEvent e) {
                controller.stopSimulation();
            }
        });

        setSize(700, 620);
        setLocationRelativeTo(null);
    }

    private JPanel createTopPanel() {
        JPanel panel = new JPanel();

        JButton tickButton = new JButton("Tick");
        JButton startButton = new JButton("Start");
        JButton pauseButton = new JButton("Pause");
        JButton resumeButton = new JButton("Resume");
        JButton stopButton = new JButton("Stop");
        JButton resetButton = new JButton("Reset");
        JButton addButton = new JButton("Add Entity");

        tickButton.addActionListener(e -> controller.tick());
        startButton.addActionListener(e -> controller.startSimulation());
        pauseButton.addActionListener(e -> controller.pauseSimulation());
        resumeButton.addActionListener(e -> controller.resumeSimulation());
        stopButton.addActionListener(e -> controller.stopSimulation());

        resetButton.addActionListener(e -> {
            entityInfoPanel.clear();
            logPanel.clear();
            controller.resetToInitialState();
        });

        addButton.addActionListener(e -> {
            AddEntityDialog dialog = new AddEntityDialog(this, controller);
            dialog.setVisible(true);
        });

        panel.add(tickButton);
        panel.add(startButton);
        panel.add(pauseButton);
        panel.add(resumeButton);
        panel.add(stopButton);
        panel.add(resetButton);
        panel.add(addButton);

        return panel;
    }
}
