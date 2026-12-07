package ecosystem.interfaces;

import ecosystem.core.Environment;

/**
 * Marks an object that can move in the environment.
 */
public interface Moveable {
    /**
     * Animals that are able to move
     * @param env
     * @return true if movement is allowed and successful
     */
    boolean Move(Environment env);
}
