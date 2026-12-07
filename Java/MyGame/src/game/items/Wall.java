package game.items;

import game.map.Position;

public class Wall extends GameItem {
    private boolean blocksMovement;

    public Wall()
    {
        super();
        blocksMovement = true;
    }
    @Override
    public String getDisplaySymbol() {
        return "W";
    }
    @Override
    public Wall copy() {
        Wall copy = new Wall();
        // Copy position & visibility
        Position pos = getPosition();
        copy.setPosition(new Position(pos.getRow(), pos.getCol()));
        copy.setVisible(isVisible());
        return copy;
    }

}
