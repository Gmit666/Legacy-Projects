package game.items;


import game.Driver.CommonUtil;
import game.map.Position;

public class PowerPotion extends Potion {

    public PowerPotion()
    {
        super();
        int random = CommonUtil.getRandomInt(5) + 1;
        super.setIncreaseAmount( random);
    }

    @Override
    public String getDisplaySymbol() {
        return "Pp";
    }

    @Override
    public String toString() {
        return "Power Potion{" +
                "increaseAmount=" + getIncreaseAmount() +
                ", isUsed=" + isUsed() +
                '}';
    }
    @Override
    public PowerPotion copy() {
        PowerPotion copy = new PowerPotion();
        // Copy the increase amount
        copy.setIncreaseAmount(this.getIncreaseAmount());
        // Copy used‐state
        if (this.isUsed()) {
            copy.Used();
        }
        // Copy position & visibility
        Position pos = getPosition();
        copy.setPosition(new Position(pos.getRow(), pos.getCol()));
        copy.setVisible(isVisible());
        return copy;
    }
}
