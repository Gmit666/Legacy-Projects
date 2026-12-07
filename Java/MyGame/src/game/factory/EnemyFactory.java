package game.factory;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.Supplier;

import game.characters.Goblin;
import game.characters.Orc;
import game.characters.Dragon;
import game.map.GameMap;
import game.map.Position;
import game.characters.Enemy;

/* === CHANGELOG (v2025-08-14) ===============================================
- Kept Supplier-based registry; removed dependencies on GameMap.hasEnemyType()
  and GameMap.randomEmptyCell().
- Added createRandom(Position), createRandomSpawned(GameMap) and internal
  findRandomEmptyCell(GameMap) that probes using map.getMapSize() + isOccupied().
- Added register(String, Supplier) and getTypes() utilities.
- Preserved create(String, Position) behavior for full compatibility.
============================================================================= */

public final class EnemyFactory {
    // Predictable iteration order (useful for GUI lists / tests)
    private static final Map<String, Supplier<? extends Enemy>> registry = new LinkedHashMap<>();
    private static final Random RNG = new Random();

    static {
        registry.put("Goblin", Goblin::new);
        registry.put("Orc",    Orc::new);
        registry.put("Dragon", Dragon::new);
    }

    private EnemyFactory() {}

    /** Register (or override) an enemy supplier by display/type name. */
    public static void register(String type, Supplier<? extends Enemy> supplier) {
        registry.put(Objects.requireNonNull(type, "type"),
                Objects.requireNonNull(supplier, "supplier"));
    }

    /** Return all known types in deterministic order. */
    public static String[] getTypes() {
        return registry.keySet().toArray(new String[0]);
    }

    /** Create a specific enemy type and place it at the given position. */
    public static Enemy create(String type, Position pos) {
        Supplier<? extends Enemy> sup = registry.get(type);
        if (sup == null) {
            throw new IllegalArgumentException("Unknown enemy type: " + type + " (known: " + registry.keySet() + ")");
        }
        Enemy e = sup.get();
        if (pos != null) e.setPosition(pos);
        return e;
    }

    /** Pick a random type uniformly from the registered types. */
    public static String chooseRandomType() {
        int idx = RNG.nextInt(registry.size());
        int i = 0;
        for (String t : registry.keySet()) {
            if (i++ == idx) return t;
        }
        return registry.keySet().iterator().next(); // fallback (shouldn’t occur)
    }

    /** Create a random enemy and place it at the provided position. */
    public static Enemy createRandom(Position pos) {
        return create(chooseRandomType(), pos);
    }

    /**
     * Create a random enemy and spawn at a random free cell.
     * Uses getMapSize() + isOccupied(Position) to probe for an empty tile.
     */
    public static Enemy createRandomSpawned(GameMap map) {
        Position spawn = findRandomEmptyCell(map);
        return createRandom(spawn);
    }

    // ─────────────────────────── internals ───────────────────────────

    private static Position findRandomEmptyCell(GameMap map) {
        int size = map.getMapSize();
        // Try up to N random cells; if none found, linear scan fallback.
        for (int tries = 0; tries < size * size; tries++) {
            int r = RNG.nextInt(size);
            int c = RNG.nextInt(size);
            Position pos = new Position(r, c);
            if (!map.isOccupied(pos)) return pos;
        }
        // Fallback: first free cell by scan; if none, (0,0)
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Position pos = new Position(r, c);
                if (!map.isOccupied(pos)) return pos;
            }
        }
        return new Position(0, 0);
    }
}
