package ecosystem.interfaces;

import ecosystem.core.Environment;

/**
 * Marks an object that can perform an action in the environment.
 */
public interface Actable {
    /**
     * Action that will be performed each tick
     * @param env
     * @return
     */
    boolean act(Environment env);
}
