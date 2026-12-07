package game.engine;

import game.characters.Enemy;
import game.characters.PlayerCharacter;
import game.items.GameItem;
import game.map.GameMap;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/* === CHANGELOG (v2025-08-14) ================================================
- Made class final + fields strictly immutable; added serialVersionUID.
- Replaced direct world-coupled ctor with factory: capture(GameWorld).
  (Avoids accidental partial construction and makes intent explicit.)
- Defensive deep copies: copy() on Player/Enemy/Item + unmodifiable Lists.
- Added Restorer strategy and applyWith(Restorer) to decouple restore logic
  from GameWorld API (prevents compile breaks if your world API changes).
- Kept revealedTiles snapshot, copied defensively.
============================================================================= */

/**
 * A snapshot (Memento) of the entire game state at one point in time.
 * <p>
 * Assumes {@link PlayerCharacter}, {@link Enemy}, and {@link GameItem}
 * expose a public {@code copy()} that returns a <b>deep</b> copy.
 */
public final class GameStateMemento implements Serializable {
    private static final long serialVersionUID = 1L;

    private final PlayerCharacter playerSnapshot;
    private final List<Enemy> enemiesSnapshot;   // unmodifiable, deep-copied
    private final List<GameItem> itemsSnapshot;  // unmodifiable, deep-copied
    private final boolean[][] revealedTiles;     // defensive deep copy

    private GameStateMemento(
            PlayerCharacter playerSnapshot,
            List<Enemy> enemiesSnapshot,
            List<GameItem> itemsSnapshot,
            boolean[][] revealedTiles
    ) {
        this.playerSnapshot = playerSnapshot;
        this.enemiesSnapshot = Collections.unmodifiableList(enemiesSnapshot);
        this.itemsSnapshot = Collections.unmodifiableList(itemsSnapshot);
        this.revealedTiles = deepCopy(revealedTiles);
    }

    /**
     * Capture the current world into a memento.
     */
    public static GameStateMemento capture(GameWorld world) {
        // 1) Clone the player
        PlayerCharacter playerCopy = world.getPlayer().copy();

        // 2) Clone each enemy
        List<Enemy> enemyCopies = new ArrayList<>(world.getEnemies().size());
        for (Enemy e : world.getEnemies()) {
            enemyCopies.add(e.copy());
        }

        // 3) Clone all items
        List<GameItem> itemCopies = new ArrayList<>(world.getItems().size());
        for (GameItem gi : world.getItems()) {
            itemCopies.add(gi.copy());
        }

        // 4) Snapshot which map-tiles are revealed
        GameMap map = GameMap.getInstance(); // If you switch to GameBoard singleton, see Integration Notes.
        int size = map.getMapSize();
        boolean[][] revealed = new boolean[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                revealed[r][c] = map.isRevealed(r, c);
            }
        }

        return new GameStateMemento(playerCopy, enemyCopies, itemCopies, revealed);
    }

    /** The deep‐copied player at snapshot time (immutable reference). */
    public PlayerCharacter getPlayerSnapshot() { return playerSnapshot; }

    /** The deep‐copied enemies at snapshot time (unmodifiable list). */
    public List<Enemy> getEnemiesSnapshot() { return enemiesSnapshot; }

    /** The deep‐copied items at snapshot time (unmodifiable list). */
    public List<GameItem> getItemsSnapshot() { return itemsSnapshot; }

    /** The revealed/unrevealed state of every tile at snapshot time (defensive copy). */
    public boolean[][] getRevealedTiles() { return deepCopy(revealedTiles); }

    /**
     * Apply this snapshot using the provided {@link Restorer} strategy.
     * This decouples the memento from your world / map API.
     */
    public void applyWith(Restorer restorer) {
        restorer.applyPlayer(playerSnapshot.copy());               // hand over a fresh copy
        restorer.applyEnemies(copyEnemies(enemiesSnapshot));       // fresh copies
        restorer.applyItems(copyItems(itemsSnapshot));             // fresh copies
        restorer.applyRevealedTiles(deepCopy(revealedTiles));      // defensive copy
    }

    /** Strategy interface the game supplies to restore snapshots safely. */
    public interface Restorer {
        void applyPlayer(PlayerCharacter player);
        void applyEnemies(List<Enemy> enemies);
        void applyItems(List<GameItem> items);
        void applyRevealedTiles(boolean[][] revealed);
    }

    // -------------------- helpers --------------------

    private static boolean[][] deepCopy(boolean[][] src) {
        boolean[][] dst = new boolean[src.length][];
        for (int i = 0; i < src.length; i++) {
            dst[i] = src[i].clone();
        }
        return dst;
    }

    private static List<Enemy> copyEnemies(List<Enemy> in) {
        List<Enemy> out = new ArrayList<>(in.size());
        for (Enemy e : in) out.add(e.copy());
        return Collections.unmodifiableList(out);
    }

    private static List<GameItem> copyItems(List<GameItem> in) {
        List<GameItem> out = new ArrayList<>(in.size());
        for (GameItem gi : in) out.add(gi.copy());
        return Collections.unmodifiableList(out);
    }
}

/* === INTEGRATION NOTES ======================================================
1) Controller / Save system:
   - Use:    controller.saveState(GameStateMemento.capture(world));
   - Load:   memento.applyWith(new GameStateMemento.Restorer() {
                @Override public void applyPlayer(PlayerCharacter p) { world.setPlayer(p); }
                @Override public void applyEnemies(List<Enemy> es)   { world.replaceEnemies(es); }
                @Override public void applyItems(List<GameItem> is)  { world.replaceItems(is); }
                @Override public void applyRevealedTiles(boolean[][] rev) {
                    GameMap map = GameMap.getInstance();
                    for (int r=0; r<rev.length; r++) {
                        for (int c=0; c<rev[r].length; c++) map.setRevealed(r,c,rev[r][c]);
                    }
                }
            });

   If your GameWorld uses different method names, adapt the anonymous Restorer accordingly.

2) Map singleton:
   - Current code uses GameMap.getInstance().
   - If you migrated to a GameBoard singleton, replace:
       GameMap map = GameMap.getInstance();
     with:
       GameMap map = GameBoard.getInstance().getMap();

3) copy() contract:
   - Ensure PlayerCharacter.copy(), Enemy.copy(), GameItem.copy() are deep copies
     (stats, position, inventory/equipment, decorators if attached, etc.).

4) Thread-safety:
   - Call capture(...) and applyWith(...) from your main game thread OR pause
     enemy AI before snapshot/restore to avoid concurrent mutation.
============================================================================= */
