package ecosystem.gui;

import ecosystem.controller.SimulationController;
import ecosystem.core.EnvironmentObserver;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.LivingEntity;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;
import java.util.TreeMap;

/**
 * Displays live statistics about the simulation.
 */
public class StatisticsPanel extends JPanel implements EnvironmentObserver {

    private final SimulationController controller;
    private final JLabel statsLabel;

    /**
     * Creates a new StatisticsPanel instance.
     * @param controller value used by this operation
     */
    public StatisticsPanel(SimulationController controller) {
        this.controller = controller;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 45));
        setBorder(new EmptyBorder(5, 8, 5, 8));

        statsLabel = new JLabel();
        statsLabel.setFont(new Font("Arial", Font.PLAIN, 13));

        add(statsLabel, BorderLayout.CENTER);

        updateStats();
    }

    private void updateStats() {
        Map<String, Integer> entityCounts = new TreeMap<>();
        int totalEnergy = 0;

        for (AbstractEntity entity : controller.getEnvironment().getEntities()) {
            String type = entity.getClass().getSimpleName();
            entityCounts.put(type, entityCounts.getOrDefault(type, 0) + 1);

            if (entity instanceof LivingEntity livingEntity) {
                totalEnergy += livingEntity.getEnergy();
            }
        }

        StringBuilder builder = new StringBuilder();

        builder.append("Ticks: ")
                .append(controller.getTickCounter())
                .append("    |    Energy: ")
                .append(totalEnergy)
                .append("    |    ");

        for (Map.Entry<String, Integer> entry : entityCounts.entrySet()) {
            builder.append(entry.getKey())
                    .append(": ")
                    .append(entry.getValue())
                    .append("    ");
        }

        statsLabel.setText(builder.toString());
    }

    /**
     * Refreshes the panel after an environment change.
     */
    @Override
    public void onEnvironmentChanged() {
        updateStats();
    }
}
