package game.items;

import game.Driver.CommonUtil;
import game.characters.PlayerCharacter;
import game.map.Position;

public class Potion extends GameItem implements Interactable {
    private int increaseAmount;
    private boolean isUsed;

    public Potion() {
        int random = CommonUtil.getRandomInt(41) + 10;
        this.increaseAmount = random;
        this.isUsed = false;
    }
    @Override
    public boolean interact(PlayerCharacter c) {
        c.addToInventory(this);
        return true;
    }
    public boolean isUsed() {
        return isUsed;
    }
    public int getIncreaseAmount() {
        return increaseAmount;
    }
    public boolean Used() {
        this.isUsed = true;
         return this.isUsed;
    }
    protected boolean setIncreaseAmount(int increaseAmount) {
        this.increaseAmount = increaseAmount;
        return this.increaseAmount > 0;
    }

    @Override
    public String getDisplaySymbol() {
        return "Hp";
    }

    @Override
    public String toString() {
        return "Potion{" +
                "increaseAmount=" + increaseAmount +
                ", isUsed=" + isUsed +
                '}';
    }
    @Override
    public Potion copy() {
        // 1) Create a new Potion
        Potion copy = new Potion();
        // 2) Copy the randomized amount and used flag
        copy.setIncreaseAmount(this.increaseAmount);
        if (this.isUsed) {
            copy.Used();
        }
        // 3) Copy position & visibility
        Position pos = getPosition();
        copy.setPosition(new Position(pos.getRow(), pos.getCol()));
        copy.setVisible(isVisible());
        return copy;
    }

}
