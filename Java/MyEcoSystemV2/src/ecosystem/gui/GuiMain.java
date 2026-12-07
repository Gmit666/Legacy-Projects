package ecosystem.gui;

import ecosystem.controller.SimulationController;
import ecosystem.core.Environment;
import ecosystem.core.SimulationEngine;

import javax.swing.*;

/**
 * Starts the GUI version of the ecosystem simulation.
 */
public class GuiMain {

    /**
     * Starts the application.
     * @param args value used by this operation
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Environment environment = new Environment(10, 10);

            SimulationEngine engine = new SimulationEngine(environment);
            SimulationController controller = new SimulationController(environment, engine);

            controller.addInitialEntities();

            MainFrame frame = new MainFrame(controller);
            frame.setVisible(true);
        });
    }
}
