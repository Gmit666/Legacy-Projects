package ecosystem.interfaces;

import ecosystem.core.Environment;
import ecosystem.entities.AbstractEntity;

import java.util.List;

/**
 * Marks an object that can sense nearby entities.
 */
public interface Sensory {
    List<AbstractEntity> sense(Environment env);
}
