package ecosystem.entities;

import ecosystem.core.Position;

import java.util.Objects;

/**
 * Base class for every entity that can exist in the ecosystem.
 */
public abstract class AbstractEntity {
    private boolean alive;
    private char symbol;
    private Position position;

    /**
     * Creates a new AbstractEntity instance.
     * @param symbol value used by this operation
     */
    public AbstractEntity(char symbol) {
        this.alive = true;
        this.symbol = symbol;
        this.position = new Position();
    }
    /**
     * Returns whether the entity is alive.
     * @return result of the operation
     */
    public boolean getAlive() {
        return alive;
    }

    /**
     * Marks the entity as dead.
     */
    public void kill() {
        this.alive = false;
    }

    /**
     * Returns the entity position.
     * @return result of the operation
     */
    public Position getPosition() {
        return position;
    }

    /**
     * Updates the entity position.
     * @param position value used by this operation
     */
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Returns the entity symbol.
     * @return result of the operation
     */
    public char getSymbol() {
        return symbol;
    }

    /**
     * Returns a readable description.
     * @return result of the operation
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + " " +
                position + " " +
                "Alive: " + alive;
    }

    /**
     * Compares this object with another object.
     * @param obj value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean equals(Object obj) {
        return this == obj;
    }

    /**
     * Returns the identity hash code.
     * @return result of the operation
     */
    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}
