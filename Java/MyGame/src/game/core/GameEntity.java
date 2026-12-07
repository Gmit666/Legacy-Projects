package game.core;

import game.map.Position;

public interface GameEntity {
    /**
     *
     *@return Position of entity
     * */
    Position getPosition();
    /**
     * set entity position
     *
     * @return true if succesful
     */
    Position setPosition(Position newPos);

    String getDisplaySymbol();
    void setVisible(boolean visible);
    boolean isVisible();
}
