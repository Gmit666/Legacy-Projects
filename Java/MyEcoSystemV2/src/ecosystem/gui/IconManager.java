package ecosystem.gui;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads and provides icons for entity types.
 */
public class IconManager {

    private static final int ICON_SIZE = 32;
    private final Map<String, ImageIcon> icons = new HashMap<>();

    /**
     * Creates a new IconManager instance.
     */
    public IconManager() {
        loadIcon("Lion", "src/resources/icons/lion.png");
        loadIcon("Deer", "src/resources/icons/deer.png");
        loadIcon("Rabbit", "src/resources/icons/rabbit.png");
        loadIcon("OakTree", "src/resources/icons/oak_tree.png");
        loadIcon("Flower", "src/resources/icons/flower.png");
        loadIcon("Rock", "src/resources/icons/rock.png");
        loadIcon("Water", "src/resources/icons/water.png");
    }

    private void loadIcon(String entityName, String path) {
        File file = new File(path);

        if (!file.exists()) {
            return;
        }

        ImageIcon original = new ImageIcon(file.getAbsolutePath());

        if (original.getIconWidth() <= 0 || original.getIconHeight() <= 0) {
            return;
        }

        Image scaledImage = original.getImage().getScaledInstance(
                ICON_SIZE,
                ICON_SIZE,
                Image.SCALE_SMOOTH
        );

        icons.put(entityName, new ImageIcon(scaledImage));
    }

    /**
     * Returns the icon for an entity type.
     * @param entityName value used by this operation
     * @return result of the operation
     */
    public ImageIcon getIcon(String entityName) {
        return icons.get(entityName);
    }
}
