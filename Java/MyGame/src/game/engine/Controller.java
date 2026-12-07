package game.engine;


import game.characters.*;
import game.combat.CombatSystem;
import game.combat.Combatant;
import game.core.GameEntity;
import game.core.Inventory;
import game.gui.CombatEffects;
import game.gui.Messages;
import game.gui.MyGui;
import game.gui.SoundManager;
import game.items.GameItem;
import game.items.PowerPotion;
import game.map.GameMap;
import game.map.Position;
import game.threads.EnemyTask;
import game.threads.Log;
import javax.swing.*;
import javax.swing.Timer;
import java.awt.*;
import java.io.*;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import game.builder.*;

public class Controller {

    private MyGui view;
    private GameWorld gameWorld;
    private GameMap gameMap;
    private PlayerCharacter player;
    private int visibleRange = 2;
    private boolean isGameOver = false;
    private boolean isGameWon = false;
    private boolean isInCombat = false;
    private Combatant currentEnemy;
    private int MaxEnemies;
    private ScheduledExecutorService enemyExecutor;
    private AtomicBoolean gameRunning = new AtomicBoolean(true);
    private final Object combatLock = new Object();
    private final BlockingQueue<String> logQueue = new LinkedBlockingQueue<>();
    private Thread logThread;
    private final AtomicBoolean isPaused = new AtomicBoolean(false);
    private Timer uiTimer;
    private long startTime;
    private final Deque<GameStateMemento> history = new ArrayDeque<>();

    public Controller(GameWorld model,MyGui view)
    {
        this.gameWorld = model;
        this.view = view;
        view.setController(this);
        CombatEffects.getInstance().setView(view);
    }
    public MyGui getView() {
        return view;
    }

    public void SwitchScreen(String screenName)
    {
        view.SwitchToPanel(screenName);
    }

    public boolean CheckPlayerName(String name)
    {
        if(name.length() > 0)
            return true;
        return false;
    }
    public boolean CheckMapSize(int size)
    {
        if(size < 10 || 50 < size)
            return false;
        return true;
    }
    public void SetMapSize(int size) {

        this.gameMap = GameMap.Initialize(size);
    }
    public PlayerCharacter getPlayer() {

        return player;
    }
    public void PlayerToWorld()
    {
        gameWorld.addPlayer(this.player);
    }

    public void GameStart() {
        gameRunning.set(true);

        // 1) fill the world
        gameWorld.FillMap();

        // 2) place the player
        this.MaxEnemies = gameWorld.getEnemies().size();
        GameWorld.getInstance().addPlayer(this.player);

        // 3) switch to the map UI and reveal around the player
        view.UpdateMap();
        SwitchScreen("Map");
        gameMap.revealEntitiesAround(this.player.getPosition(), visibleRange);
        view.UpdateMap();

        // 4) now that the initial map is correctly revealed, clear + snapshot
        history.clear();
        history.push(gameWorld.saveState());

        // 5) start enemy threads
        startEnemyThreads(gameWorld.getEnemies());

        // 6) start logging, timer, etc
        logThread = new Thread(new Log(logQueue, "game_log.txt"));
        logThread.start();
        Messages.setFileLogQueue(logQueue);
        log("::NEW_GAME::");

        startTime = System.currentTimeMillis();
        startUITimer();
    }


    public boolean handlePotionSelection(PlayerCharacter player, Component parentComponent) {
        Inventory inventory = player.getInventory();
        java.util.List<GameItem> items = inventory.getItems();

        if (items.isEmpty()) {
            JOptionPane.showMessageDialog(parentComponent, "Your inventory is empty.");
            return false;
        }

        // Build display names and item mapping
        String[] itemNames = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            GameItem item = items.get(i);
            if (item instanceof game.items.Potion potion) {
                String type = potion.getClass().getSimpleName().replace("Potion", "");
                itemNames[i] = type + " Potion (+ " + potion.getIncreaseAmount() + ")";
            } else {
                itemNames[i] = item.getClass().getSimpleName();
            }
        }

        // Show selection dialog
        String selected = (String) JOptionPane.showInputDialog(
                parentComponent,
                "Select a potion to use:",
                "Inventory",
                JOptionPane.PLAIN_MESSAGE,
                null,
                itemNames,
                itemNames[0]
        );

        if (selected == null) return false;

        // Match by index
        for (int i = 0; i < itemNames.length; i++) {
            if (itemNames[i].equals(selected)) {
                GameItem item = items.get(i);
                if (item instanceof PowerPotion) {
                    player.usePowerPotion();
                    SoundManager.playSound("Potion_Drink.wav");

                } else {
                    player.usePotion();
                    SoundManager.playSound("Potion_Drink.wav");

                }
                return true;
            }
        }

        return false;
    }


    public boolean getisInCombat()
    {

        return isInCombat;
    }

    public boolean attemptAttackWithinRange(PlayerCharacter player, int range) {
        history.push(gameWorld.saveState());
        GameMap map = GameMap.getInstance();
        Position playerPos = player.getPosition();

        for (int row = 0; row < map.getMapSize(); row++) {
            for (int col = 0; col < map.getMapSize(); col++) {
                Position targetPos = new Position(row, col);

                if (playerPos.distanceTo(targetPos) > range) continue;

                GameEntity entity = map.getEntityAt(targetPos);
                if (entity instanceof Combatant combatant) {
                    setCurrentEnemy(combatant);
                    setInCombat(true);

                    CombatSystem.resolveCombat(player, combatant, CombatSystem.PlayerCombatChoices.Attack);

                    if (combatant instanceof Enemy defeatedEnemy && defeatedEnemy.isDead()) {
                        map.clearEntitiesAt(targetPos);
                        gameWorld.spawnTreasure(defeatedEnemy);
                        setInCombat(false);
                    }

                    return true;
                }
            }
        }

        return false;
    }


    public void setCurrentEnemy(Combatant enemy) {
        this.currentEnemy = enemy;
    }
    public Combatant getCurrentEnemy() {
        return currentEnemy;
    }
    public int getMaxEnemies() {
        return MaxEnemies;
    }
    public boolean getGameOver() {
        return isGameOver;
    }

    public void setGameOver(boolean gameOver) {
        isGameOver = gameOver;
    }

    public void setInCombat(boolean b) {
        isInCombat = b;
        if (!b) {
            CombatSystem.resetEnemyAttacks();
        }
    }
    public void isGameOver() {
        if(MaxEnemies == view.getEnemiesSlayed())
        {
            isGameOver = true;
        }
    }

    public void ResetGame() {
        // 1) clear model state
        gameMap    = null;
        player     = null;
        isGameOver = false;
        isGameWon  = false;
        isInCombat = false;
        MaxEnemies = 0;

        // 2) reset singletons
        GameWorld.reset();
        GameMap.reset();
        gameWorld = GameWorld.getInstance();
        gameMap   = GameMap.getInstance();

        // (no player in the world yet; we’ll rebuild when the user starts a new game)

        // 3) stop threads & timer
        StopEnemy();
        if (uiTimer != null) uiTimer.stop();

        // 4) reset GUI state
        view.resetGuiState();
        view.clearCurrentMapBackground();

        // 5) go back to the initialize panel (don’t touch the map)
        SwitchScreen("Initialize");
    }



    public void startEnemyThreads(List<Enemy> enemies) {
        // fixed pool of exactly 3 threads
        enemyExecutor = Executors.newScheduledThreadPool(3);

        // schedule each existing enemy
        for (Enemy e : enemies) {
            scheduleEnemyTask(e);
        }
    }

    /** (formerly private) helper to schedule one EnemyTask */
    public void scheduleEnemyTask(Enemy e) {
        int delay = 500 + new Random().nextInt(1000);
        enemyExecutor.scheduleAtFixedRate(
                new EnemyTask(e, player, gameMap, gameRunning, combatLock, this),
                0,
                delay,
                TimeUnit.MILLISECONDS
        );
    }

    public void StopEnemy() {
        gameRunning.set(false);
        enemyExecutor.shutdownNow(); // forcefully stop all threads
    }
    public void refreshMap() {
        SwingUtilities.invokeLater(() -> view.UpdateMap());
    }
    public Object getCombatLock() {
        return combatLock;
    }
    public void log(String message) {
        logQueue.add(message);
    }
    public void setPaused(boolean paused) {
        isPaused.set(paused);
    }

    public boolean isPaused() {
        return isPaused.get();
    }
    public void startUITimer() {
        if (uiTimer != null) {
            uiTimer.stop();
        }
        int updatesPerSecond = 4;
        int delay = 1000 / updatesPerSecond;

        uiTimer = new Timer(delay, e -> {
            long elapsedMillis = System.currentTimeMillis() - startTime;
            int elapsedSeconds = (int) (elapsedMillis / 1000);

            view.UpdateTime(elapsedSeconds);
            view.UpdateMap();
        });

        uiTimer.setInitialDelay(0);
        uiTimer.start();
    }
    public int getElapsedTime() {
        return (int) ((System.currentTimeMillis() - startTime) / 1000);
    }
    public void stopUITimer() {
        if (uiTimer != null) uiTimer.stop();
    }

    public void undoLastAction() {
        if (history.size() <= 1) return;

        // 1) Tear down old threads & timer
        StopEnemy();
        stopUITimer();

        // 2) Pop & restore the previous snapshot
        history.pop();
        GameStateMemento prev = history.peek();
        gameWorld.restoreState(prev);

        // 3) Sync controller & clear combat
        this.player = gameWorld.getPlayer();
        setInCombat(false);
        setCurrentEnemy(null);

        // 4) Restart enemy threads on restored enemies
        gameRunning.set(true);
        startEnemyThreads(gameWorld.getEnemies());

        // 5) Rebuild the UI
        view.rebuildMap();
        view.UpdateStats(this.player);

        // 6) Restart the UI timer (preserving elapsed time)
        //    Here we leave startTime untouched so elapsedTime reflects
        //    time since the original game start, then resume updating.
        startUITimer();
    }




    public void saveState() {
        history.push(gameWorld.saveState());
    }

    /** Write the latest snapshot to a file */
    public void saveToFile(String path) throws IOException {
        GameStateMemento m = history.peek();       // latest state
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(m);
        }
    }

    /** Read a snapshot from a file and restore it */
    public void loadFromFile(String path) throws IOException, ClassNotFoundException {
        // 1) Tear down any running game threads and timer
        StopEnemy();       // shuts down old executor, sets gameRunning=false
        stopUITimer();     // stops the Swing timer

        // 2) Read the saved snapshot
        GameStateMemento m;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            m = (GameStateMemento) in.readObject();
        }

        // 3) Restore world state
        gameWorld.restoreState(m);

        // 4) Rebuild controller state
        this.player = gameWorld.getPlayer();
        setInCombat(false);
        setCurrentEnemy(null);

        // 5) Reset history for Undo
        history.clear();
        history.push(m);

        // 6) Restart enemy threads on restored enemies
        gameRunning.set(true);
        startEnemyThreads(gameWorld.getEnemies());

        // 7) Rebuild the GUI
        view.rebuildMap();
        view.UpdateStats(this.player);

        // 8) Restart the UI timer from now
        startTime = System.currentTimeMillis();
        startUITimer();
    }

    public void endGame() {
        stopUITimer();
        log("::END_GAME::");
        view.AddGamePanel(view.EndGamePanel(), "EndGame");
        SwitchScreen("EndGame");
    }

    public void setPlayer(PlayerCharacter p) {
        this.player = p;
    }

    public int getVisibleRange() {
        return visibleRange;
    }
    public GameWorld getGameWorld() {
        return gameWorld;
    }


}
