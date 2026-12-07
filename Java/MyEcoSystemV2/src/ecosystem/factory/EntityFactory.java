package ecosystem.factory;

import ecosystem.core.Position;
import ecosystem.entities.AbstractEntity;
import ecosystem.entities.animals.Deer;
import ecosystem.entities.animals.Lion;
import ecosystem.entities.animals.Rabbit;
import ecosystem.entities.plants.Flower;
import ecosystem.entities.plants.OakTree;
import ecosystem.entities.resources.Rock;
import ecosystem.entities.resources.Water;

import java.util.List;

/**
 * Factory Method Pattern.
 * Centralizes the creation of simulation entities according to type, position, and initial energy.
 */
public class EntityFactory {

    /**
     * Creates an entity according to the requested type.
     *
     * @param type entity type name
     * @param position initial position
     * @param initialEnergy initial energy for living entities
     * @return created entity or null if the type is unsupported
     */
    public static AbstractEntity createEntity(String type,
                                              Position position,
                                              int initialEnergy) {

        AbstractEntity entity;

        switch (type) {

            case "Lion":
                entity = new Lion();
                break;

            case "Deer":
                entity = new Deer();
                break;

            case "Rabbit":
                entity = new Rabbit();
                break;

            case "OakTree":
                entity = new OakTree();
                break;

            case "Flower":
                entity = new Flower();
                break;

            case "Rock":
                entity = new Rock();
                break;

            case "Water":
                entity = new Water();
                break;

            default:
                return null;
        }

        entity.setPosition(position);

        if (entity instanceof ecosystem.entities.LivingEntity livingEntity) {
            livingEntity.setEnergy(initialEnergy);
        }

        return entity;
    }

    /**
     * Returns all entity types supported by the factory.
     *
     * @return supported entity type names
     */
    public static List<String> getSupportedTypes() {
        return List.of(
                "Lion",
                "Deer",
                "Rabbit",
                "OakTree",
                "Flower",
                "Rock",
                "Water"
        );
    }

    private EntityFactory() {
    }
}