package game.gui;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class SpriteManager {
    public final ImageIcon Warrior;
    public final ImageIcon Archer;
    public final ImageIcon Mage;
    public final ImageIcon Goblin;
    public final ImageIcon Orc;
    public final ImageIcon Dragon;
    public final ImageIcon Treasure;
    public final ImageIcon Health_Potion;
    public final ImageIcon Power_Potion;
    public final ImageIcon Wall;

    SpriteManager() {
        Warrior       = loadAndScale("/sprites/Warrior.png");
        Archer        = loadAndScale("/sprites/Archer.png");
        Mage          = loadAndScale("/sprites/Mage.png");
        Goblin        = loadAndScale("/sprites/Goblin.png");
        Orc           = loadAndScale("/sprites/Orc.png");
        Dragon        = loadAndScale("/sprites/Dragon.png");
        Treasure      = loadAndScale("/sprites/Treasure.png");
        Health_Potion = loadAndScale("/sprites/Health_Potion.png");
        Power_Potion  = loadAndScale("/sprites/Power_Potion.png");
        Wall          = loadAndScale("/sprites/Wall.png");
    }
    private ImageIcon loadAndScale(String path) {
        ImageIcon original = new ImageIcon(Objects.requireNonNull(getClass().getResource(path)));
        Image scaled = original.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }
}
