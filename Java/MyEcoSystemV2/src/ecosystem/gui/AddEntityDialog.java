package ecosystem.gui;

import ecosystem.controller.SimulationController;

import javax.swing.*;
import java.awt.*;
import ecosystem.factory.EntityFactory;

public class AddEntityDialog extends JDialog {

    private final JTextField energyField;

    /**
     * Creates a dialog for adding a new entity to the simulation.
     *
     * @param parent parent frame of the dialog
     * @param controller controller used to add the entity
     */
    public AddEntityDialog(JFrame parent, SimulationController controller) {
        super(parent, "Add Entity", true);

        setLayout(new GridLayout(5, 2, 5, 5));

        JComboBox<String> typeBox = new JComboBox<>(
                EntityFactory.getSupportedTypes().toArray(new String[0])
        );

        JTextField rowField = new JTextField();
        JTextField colField = new JTextField();
        energyField = new JTextField("50");

        JButton addButton = new JButton("Add");
        JButton cancelButton = new JButton("Cancel");

        add(new JLabel("Type:"));
        add(typeBox);

        add(new JLabel("Row:"));
        add(rowField);

        add(new JLabel("Col:"));
        add(colField);

        add(new JLabel("Initial Energy:"));
        add(energyField);

        add(addButton);
        add(cancelButton);

        addButton.addActionListener(e -> {
            try {
                String type = (String) typeBox.getSelectedItem();
                int row = Integer.parseInt(rowField.getText());
                int col = Integer.parseInt(colField.getText());
                int initialEnergy = Integer.parseInt(energyField.getText());

                boolean added = controller.addEntity(type, row, col, initialEnergy);

                if (!added) {
                    JOptionPane.showMessageDialog(this, "Could not add entity.");
                    return;
                }

                dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Row, column and energy must be numbers.");
            }
        });

        cancelButton.addActionListener(e -> dispose());

        pack();
        setLocationRelativeTo(parent);
    }
}