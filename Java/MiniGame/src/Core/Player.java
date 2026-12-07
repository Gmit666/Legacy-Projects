package Core;

import java.util.List;

public class Player {
    private String name;
    private int BaseHealth;
    private int resources;
    private List<Entity> list;

    public Player(String name, int baseHealth, int resources) {
        this.name = name;
        this.BaseHealth = baseHealth;
    }
}
