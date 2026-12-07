package ecosystem.interfaces;

import ecosystem.core.Environment;

/**
 * Marks an object that can create offspring.
 */
public interface Reproducible {
    /**
     * Entity that can Reproduce
     */
    boolean reproduce(Environment env);
}
