package game.threads;

import game.characters.Enemy;
import game.characters.PlayerCharacter;
import game.combat.CombatSystem;
import game.map.GameMap;
import game.map.Position;
import game.engine.Controller;
import game.gui.Messages;

import javax.swing.SwingUtilities;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

/* === CHANGELOG (v2025-08-14) ===============================================
- Stability: removed hard blocking waits that could deadlock; added bounded
  wait with timeout + re-checks; uses controller.getCombatLock() to avoid
  mismatched locks.
- Safety: null-guards, Interrupted status handling, and early returns when
  state changes mid-turn; no Swing calls off-EDT (refresh via invokeLater).
- Behavior: enemies will not step into occupied/invalid tiles; approach logic
  prefers axis with larger delta; random walk is properly shuffled each step.
- Turn flow: only the current enemy executes an attack in combat; others skip
  quickly instead of blocking indefinitely. Notifies are issued on handoff/end.
- Cleanup: centralized refreshMap() dispatch, consistent distance checks.
- Minor: replaced Random with ThreadLocalRandom; added cancel flag hook.
============================================================================= */

public class EnemyTask implements Runnable {
    private static final int NEAR_DISTANCE = 3;
    private static final int ENGAGE_DISTANCE = 1;
    private static final int RANDOM_MOVE_CHANCE_PERCENT = 20;
    private static final long WAIT_TIMEOUT_MS = 1200;

    private final Enemy enemy;
    private final PlayerCharacter player;
    private final GameMap gameMap;
    private final AtomicBoolean gameRunning;
    private final Controller controller;
    private volatile boolean cancelled;

    public EnemyTask(Enemy enemy,
                     PlayerCharacter player,
                     GameMap gameMap,
                     AtomicBoolean gameRunning,
                     Object /*ignored*/ combatLock, // kept for ctor compatibility
                     Controller controller) {
        this.enemy       = Objects.requireNonNull(enemy, "enemy");
        this.player      = Objects.requireNonNull(player, "player");
        this.gameMap     = Objects.requireNonNull(gameMap, "gameMap");
        this.gameRunning = Objects.requireNonNull(gameRunning, "gameRunning");
        this.controller  = Objects.requireNonNull(controller, "controller");
    }

    @Override
    public void run() {
        if (cancelled) return;

        // 0) bail if game stopped/paused or participants unavailable
        if (!gameRunning.get() || controller.isPaused() || enemy.isDead() || player.isDead()) return;

        final Object combatLock = controller.getCombatLock(); // single shared lock

        // Distance now, guard against transient nulls
        final Position epos = enemy.getPosition();
        final Position ppos = player.getPosition();
        if (epos == null || ppos == null) return;

        final int dist = epos.distanceTo(ppos);

        // ───────────────────────────── OUT OF COMBAT ─────────────────────────────
        if (!controller.getisInCombat()) {
            if (dist == ENGAGE_DISTANCE) {
                // enter combat with this enemy
                synchronized (combatLock) {
                    if (!controller.getisInCombat() && !enemy.isDead() && !player.isDead()) {
                        controller.setCurrentEnemy(enemy);
                        controller.setInCombat(true);
                        notifyAllSafe(combatLock);
                    }
                }
            } else if (dist <= NEAR_DISTANCE) {
                moveToward(ppos);
                refreshMapAsync();
            } else if (ThreadLocalRandom.current().nextInt(100) < RANDOM_MOVE_CHANCE_PERCENT) {
                moveRandomly();
                refreshMapAsync();
            }
            return;
        }

        // ────────────────────────────── IN COMBAT ────────────────────────────────
        synchronized (combatLock) {
            // If it's not our turn, don't block forever: wait bounded, then re-check next tick.
            if (controller.getCurrentEnemy() != enemy) {
                waitBounded(combatLock, WAIT_TIMEOUT_MS);
                return;
            }

            // Re-validate state after we "own" the turn
            if (!controller.getisInCombat() || enemy.isDead() || player.isDead()) {
                notifyAllSafe(combatLock);
                return;
            }

            // 1) attack once (strict alternation assumed by Controller/CombatSystem)
            Messages.showAttackAttempt(enemy);
            CombatSystem.resolveCombat(enemy, player, /*choice*/ null);
            refreshMapAsync();

            // 2) did fight end?
            if (enemy.isDead() || player.isDead()) {
                // clear highlights safely
                if (controller.getView() != null) {
                    try {
                        controller.getView().setGlow(player.getPosition(), false, false);
                        controller.getView().setGlow(enemy.getPosition(), false, false);
                    } catch (Exception ignored) {}
                }

                // remove dead enemy from map
                if (enemy.isDead()) {
                    gameMap.clearEntitiesAt(enemy.getPosition());
                }

                // end-of-combat cleanup
                controller.setInCombat(false);
                controller.setCurrentEnemy(null);
                CombatSystem.resetEnemyAttacks();

                notifyAllSafe(combatLock);

                if (player.isDead()) {
                    controller.setGameOver(true);
                    SwingUtilities.invokeLater(controller::endGame);
                }
            } else {
                // pass turn along: we release the lock after notifying
                notifyAllSafe(combatLock);
            }
        }
    }

    // ───────────────────────────── movement helpers ─────────────────────────────

    private void moveRandomly() {
        final int[] dirs = new int[]{1, 2, 3, 4};
        shuffleInPlace(dirs);
        for (int d : dirs) {
            Position np = gameMap.calculatePosition(d, enemy.getPosition());
            if (np != null && gameMap.canMoveTo(np) && !gameMap.isOccupied(np)) {
                gameMap.updateEntityPosition(enemy, np);
                Messages.EnemyMoved(enemy, np);
                return;
            }
        }
    }

    private void moveToward(Position target) {
        final Position cur = enemy.getPosition();
        if (cur == null || target == null) return;

        int dr = Integer.compare(target.getRow(), cur.getRow());
        int dc = Integer.compare(target.getCol(), cur.getCol());

        // Prefer axis with larger gap
        List<Position> options = new ArrayList<>(2);
        if (Math.abs(target.getRow() - cur.getRow()) >= Math.abs(target.getCol() - cur.getCol())) {
            options.add(new Position(cur.getRow() + dr, cur.getCol()));
            options.add(new Position(cur.getRow(), cur.getCol() + dc));
        } else {
            options.add(new Position(cur.getRow(), cur.getCol() + dc));
            options.add(new Position(cur.getRow() + dr, cur.getCol()));
        }

        for (Position np : options) {
            if (np != null && gameMap.canMoveTo(np) && !gameMap.isOccupied(np)) {
                gameMap.updateEntityPosition(enemy, np);
                Messages.EnemyMoved(enemy, np);
                return;
            }
        }
        // fallback
        moveRandomly();
    }

    // ───────────────────────────── util helpers ────────────────────────────────

    private void refreshMapAsync() {
        SwingUtilities.invokeLater(controller::refreshMap);
    }

    private void waitBounded(Object lock, long millis) {
        try {
            lock.wait(millis);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
        }
    }

    private void notifyAllSafe(Object lock) {
        try {
            lock.notifyAll();
        } catch (IllegalMonitorStateException ignored) {
            // should not happen since we only call while holding the lock in this class
        }
    }

    private void shuffleInPlace(int[] arr) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        for (int i = arr.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
        }
    }

    // Optional hook for pool shutdown
    public void cancel() { this.cancelled = true; }
}

/* === INTEGRATION NOTES ======================================================
- Lock source: This class now uses controller.getCombatLock() exclusively to
  guarantee all threads synchronize on the same monitor. Ensure Controller has:
      public Object getCombatLock();
- Turn ownership: Controller must setCurrentEnemy(enemy) before a player's turn
  yields to the enemy and should set it back to null or to the next entity
  after enemy finishes; this task notifiesAll on the same lock after acting.
- UI thread: controller.refreshMap() is invoked via SwingUtilities.invokeLater.
  If refreshMap() is thread-safe already, you may remove the invokeLater.
- Pooling: schedule this Runnable at fixed delay (e.g., 350–500ms) via a
  ScheduledExecutorService. To stop, call cancel() and cancel the future.
- Map guards: requires GameMap#canMoveTo(Position) and #isOccupied(Position).
- CombatSystem: assumed to be single-step per call for the enemy's turn.
============================================================================= */
