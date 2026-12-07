package ecosystem.entities.resources;

/**
 * Represents a blocking rock resource.
 */
public class Rock extends Resource {

    private boolean blocksMovement;

    /**
     * Creates a new Rock instance.
     */
    public Rock() {
        super('X');
        this.blocksMovement = true;
    }

    /**
     * Returns whether the rock blocks movement.
     * @return result of the operation
     */
    public boolean isBlockingMovement() {
        return blocksMovement;
    }


}
