package ecosystem.gui;

import ecosystem.core.Environment;
import ecosystem.core.EnvironmentObserver;
import ecosystem.core.Position;
import ecosystem.decorators.EntityDecorator;
import ecosystem.entities.AbstractEntity;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

/**
 * Panel that displays the environment grid and handles entity selection.
 */
public class EnvironmentPanel extends JPanel implements EnvironmentObserver {

    private final Environment environment;
    private final EntityInfoPanel entityInfoPanel;
    private final IconManager iconManager;

    private AbstractEntity selectedEntity;

    /**
     * Creates the environment grid panel.
     *
     * @param environment simulation environment
     * @param entityInfoPanel panel used to display selected entity details
     */
    public EnvironmentPanel(Environment environment, EntityInfoPanel entityInfoPanel) {
        this.environment = environment;
        this.entityInfoPanel = entityInfoPanel;
        this.iconManager = new IconManager();
        this.selectedEntity = null;

        setLayout(new GridLayout(environment.getRows(), environment.getCols()));
        refresh();
    }

    private void refresh() {
        removeAll();
        updateSelectedEntityAfterChanges();

        for (int row = 0; row < environment.getRows(); row++) {
            for (int col = 0; col < environment.getCols(); col++) {
                add(createCell(row, col));
            }
        }

        revalidate();
        repaint();
    }

    private void updateSelectedEntityAfterChanges() {
        if (selectedEntity == null) {
            return;
        }

        if (environment.containsEntity(selectedEntity)) {
            entityInfoPanel.showEntity(selectedEntity);
            return;
        }

        for (AbstractEntity entity : environment.getEntities()) {
            if (entity instanceof EntityDecorator decorator && decorator.wraps(selectedEntity)) {
                selectedEntity = entity;
                entityInfoPanel.showEntity(selectedEntity);
                return;
            }

            if (selectedEntity instanceof EntityDecorator selectedDecorator &&
                    selectedDecorator.getDecoratedEntity() == entity) {
                selectedEntity = entity;
                entityInfoPanel.showEntity(selectedEntity);
                return;
            }
        }

        selectedEntity = null;
        entityInfoPanel.clear();
    }

    private JLabel createCell(int row, int col) {
        Position position = new Position(row, col);
        AbstractEntity entity = environment.getEntityAt(position);

        JLabel cell = new JLabel("", SwingConstants.CENTER);
        cell.setOpaque(true);
        cell.setBorder(new LineBorder(Color.GRAY));
        cell.setBackground(Color.WHITE);
        cell.setPreferredSize(new Dimension(36, 36));

        if (entity != null) {
            ImageIcon icon = iconManager.getIcon(getIconKey(entity));

            if (icon != null) {
                cell.setIcon(icon);
            } else {
                cell.setText(String.valueOf(entity.getSymbol()));
            }

            cell.setToolTipText(entity.toString());

            if (entity == selectedEntity) {
                cell.setBorder(new LineBorder(Color.BLUE, 3));
            }

            cell.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseClicked(java.awt.event.MouseEvent e) {
                    selectedEntity = entity;
                    entityInfoPanel.showEntity(entity);
                    refresh();
                }
            });
        }

        return cell;
    }

    private String getIconKey(AbstractEntity entity) {
        if (entity instanceof EntityDecorator decorator) {
            return decorator.getDecoratedEntity().getClass().getSimpleName();
        }

        return entity.getClass().getSimpleName();
    }

    /**
     * Refreshes the grid when the environment changes.
     */
    @Override
    public void onEnvironmentChanged() {
        refresh();
    }
}