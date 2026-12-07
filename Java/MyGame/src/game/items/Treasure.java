package game.items;

import game.Driver.CommonUtil;
import game.characters.PlayerCharacter;
import game.engine.GameWorld;
import game.gui.Messages;
import game.map.Position;

public class Treasure extends GameItem implements Interactable {
    private int value;
    private boolean collected;


    public Treasure(int value) {
        this.value = value;
        collected = false;
    }
    @Override
    public boolean interact(PlayerCharacter c) {
        int random = CommonUtil.getRandomInt(100);
        if(random < 50)
        {
            c.updateTreasurePoint(this.value);
            Messages.TreasureCollcted(this.value);
            return Prize();
        }
        return Prize();
    }
    public boolean Prize()
    {
        int random = CommonUtil.getRandomInt(100);
        if(random <= 17)
        {
            PowerPotion pp = new PowerPotion();
            GameWorld.getInstance().DropItem(this.getPosition(),pp);
            Messages.PowerPotionDropped();
            return true;
        }
        else if(random < 33)
        {
            Potion p = new Potion();
            GameWorld.getInstance().DropItem(this.getPosition(),p);
            Messages.PotionDropped();
            return true;
        }
        return false;
    }
    public int getValue() {
        return value;
    }
    public boolean isCollected() {
        return collected;
    }
    public void setCollected(boolean collected) {
        this.collected = collected;
    }
    @Override
    public String getDisplaySymbol() {
        return "Tr";
    }
    @Override
    public Treasure copy() {
        Treasure copy = new Treasure(this.value);
        // Copy collected state
        copy.setCollected(this.collected);
        // Copy position & visibility
        Position pos = getPosition();
        copy.setPosition(new Position(pos.getRow(), pos.getCol()));
        copy.setVisible(isVisible());
        return copy;
    }


}
