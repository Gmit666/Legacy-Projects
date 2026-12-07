package game.items;

import game.core.GameEntity;
import game.map.Position;

public abstract class GameItem implements GameEntity {
    private Position position;
    private boolean blocksMovement;
    private String description;
    private boolean isVisible;
    public abstract GameItem copy();

    public GameItem()
    {
        position = new Position();
        blocksMovement = true;
        description = "";
        isVisible = false;
    }
    public boolean isVisible() {
        return isVisible;
    }
    @Override
    public Position getPosition() {
        return position;
    }

    @Override
    public Position setPosition(Position newPos) {
        return position = newPos;
    }

    @Override
    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }
}
