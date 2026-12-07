package ecosystem.gui;

import ecosystem.controller.SimulationController;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.LivingEntity;

import javax.swing.*;
import java.awt.*;

/**
 * Panel that displays information about the selected entity and allows effects to be applied.
 */
public class EntityInfoPanel extends JPanel {

    private final SimulationController controller;
    private final JTextArea infoArea;
    private AbstractEntity selectedEntity;

    /**
     * Creates the selected entity information panel.
     *
     * @param controller simulation controller
     */
    public EntityInfoPanel(SimulationController controller) {
        this.controller = controller;
        this.selectedEntity = null;

        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(160, 180));

        JLabel title = new JLabel("Selected Entity", SwingConstants.CENTER);

        infoArea = new JTextArea();
        infoArea.setEditable(false);
        infoArea.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        JButton poisonButton = new JButton("Apply Poison");
        JButton speedButton = new JButton("Apply Speed Boost");

        poisonButton.addActionListener(e -> applyPoison());
        speedButton.addActionListener(e -> applySpeedBoost());

        buttonPanel.add(poisonButton);
        buttonPanel.add(speedButton);

        add(title, BorderLayout.NORTH);
        add(new JScrollPane(infoArea), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * Displays the selected entity details.
     *
     * @param entity selected entity
     */
    public void showEntity(AbstractEntity entity) {
        this.selectedEntity = entity;

        if (entity == null) {
            infoArea.setText("");
            return;
        }

        StringBuilder builder = new StringBuilder();

        builder.append("Type: ")
                .append(entity.getClass().getSimpleName())
                .append("\n");

        builder.append("Position: ")
                .append(entity.getPosition())
                .append("\n");

        builder.append("Alive: ")
                .append(entity.getAlive())
                .append("\n");

        builder.append("Symbol: ")
                .append(entity.getSymbol())
                .append("\n");

        if (entity instanceof LivingEntity livingEntity) {
            builder.append("Energy: ")
                    .append(livingEntity.getEnergy())
                    .append("/")
                    .append(livingEntity.getMaxEnergy())
                    .append("\n");
        }

        builder.append("\n")
                .append(entity);

        infoArea.setText(builder.toString());
    }

    private void applyPoison() {
        if (selectedEntity == null) {
            JOptionPane.showMessageDialog(this, "No entity selected.");
            return;
        }

        boolean applied = controller.applyPoison(selectedEntity);

        if (!applied) {
            JOptionPane.showMessageDialog(this, "Could not apply poison.");
            return;
        }

        clear();
    }

    private void applySpeedBoost() {
        if (selectedEntity == null) {
            JOptionPane.showMessageDialog(this, "No entity selected.");
            return;
        }

        boolean applied = controller.applySpeedBoost(selectedEntity);

        if (!applied) {
            JOptionPane.showMessageDialog(this, "Could not apply speed boost.");
            return;
        }

        clear();
    }

    /**
     * Clears the selected entity details.
     */
    public void clear() {
        selectedEntity = null;
        infoArea.setText("");
    }
}