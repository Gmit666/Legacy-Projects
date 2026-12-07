package ecosystem.entities.resources;

import ecosystem.entities.AbstractEntity;
import ecosystem.entities.StaticEntity;

/**
 * Base class for static resource entities.
 */
public abstract class Resource extends StaticEntity {

    /**
     * Creates a new Resource instance.
     * @param symbol value used by this operation
     */
    public Resource(char symbol) {
        super(symbol);
    }
}
