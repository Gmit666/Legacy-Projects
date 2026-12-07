package ecosystem.entities;

/**
 * Base class for non-moving entities in the ecosystem.
 */
public abstract class StaticEntity extends AbstractEntity {

    /**
     * Creates a new StaticEntity instance.
     * @param symbol value used by this operation
     */
    public StaticEntity(char symbol) {
        super(symbol);
    }
}
