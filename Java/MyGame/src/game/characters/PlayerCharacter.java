package game.characters;

import game.core.Inventory;
import game.items.GameItem;
import game.items.Potion;
import game.items.PowerPotion;


public abstract class PlayerCharacter extends AbstractCharacter {
    private String name;
    private Inventory inventory;
    private int treasurePoints;
    public abstract PlayerCharacter copy();

    public PlayerCharacter(String name) {
        super();
        this.name = name;
        inventory = new Inventory();
        treasurePoints = 0;
        this.setVisible(true);
    }

    public String getName() {
        return name;
    }
    public Inventory getInventory()
    {
        return inventory;
    }
    public boolean addToInventory(GameItem item) {

        return inventory.addItem(item);
    }
    public boolean usePotion()
    {
        if(!inventory.isEmpty())
        {
            for (GameItem item : inventory.getItems()) {
                if (item instanceof Potion) {
                    super.heal(((Potion) item).getIncreaseAmount());
                    ((Potion) item).Used();
                    inventory.RemoveItem(item);
                    return true;
                }
            }
        }
        return false;
    }
    public boolean usePowerPotion()
    {
        if(!inventory.isEmpty()) {
            for (GameItem item : inventory.getItems()) {
                if (item instanceof PowerPotion) {
                    ((Potion) item).Used();
                    super.UpdatePower(((PowerPotion) item).getIncreaseAmount());
                    inventory.RemoveItem(item);
                    return true;
                }

            }
        }
        return false;
    }
    public boolean updateTreasurePoint(int amount)
    {
        treasurePoints += amount;
        return true;
    }
    public int getTreasurePoints()
    {
        return treasurePoints;
    }

    @Override
    public String getDisplaySymbol() {
        return "";
    }
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                "name='" + name + "', " +
                super.toString() +
                ", treasurePoints=" + treasurePoints +
                "}";
    }

}
