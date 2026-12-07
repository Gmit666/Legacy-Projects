package game.engine;

import game.Driver.CommonUtil;
import game.characters.*;
import game.combat.Combatant;
import game.combat.PhysicalAttacker;
import game.core.GameEntity;
import game.decorators.CamouflageEnemyDecorator;
import game.decorators.EnragedEnemyDecorator;
import game.decorators.VampiricEnemyDecorator;
import game.factory.EnemyFactory;
import game.items.*;
import game.map.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* === CHANGELOG (v2025-08-14) ===============================================
- Fixed: saveState() now uses GameStateMemento.capture(this) to match the new
  memento API (constructor GameStateMemento(GameWorld) no longer exists).
- Safety: added null-guard in getPlayer(); minor formatting/cleanup.
- No gameplay logic changes beyond the memento call.
============================================================================= */

public class GameWorld {
    private List<PlayerCharacter> players;
    private List<Enemy> enemies;
    private List<GameItem> items;
    private GameMap map;
    private static GameWorld instance;

    public static GameWorld getInstance() {
        if (instance == null) {
            instance = new GameWorld();
        }
        return instance;
    }

    private GameWorld() {
        players = new ArrayList<>();
        enemies = new ArrayList<>();
        items = new ArrayList<>();
    }

    public static void reset() {
        instance = null;
    }

    public PlayerCharacter getPlayer() {
        return players.isEmpty() ? null : players.get(0);
    }

    public void addPlayer(PlayerCharacter player) {
        players.add(player);
        player.setPosition(map.getRandomEmptyPosition());
        map.addEntity(player.getPosition(), player);
    }

    public void spawnEntity(Position pos) {
        int roll = CommonUtil.getRandomInt(100);

        if (roll < 30) {          // 30% Enemy
            spawnEnemy(pos);
        } else if (roll < 40) {   // 10% Wall (30-39)
            spawnWall(pos);
        } else if (roll < 60) {   // 20% Potion (40-59)
            spawnPotion(pos);
        }
        // else do nothing (40% chance)
    }

    // file: game/engine/GameWorld.java

    public Enemy spawnEnemy(Position pos) {
        // 1) Create the base Enemy
        String[] types  = EnemyFactory.getTypes();
        String   choice = types[ CommonUtil.getRandomInt(types.length) ];
        Enemy    base   = EnemyFactory.create(choice, pos);

        // 2) Wrap it in exactly one decorator (for visual/combat effects on‐map)
        Combatant decorated;
        switch ( CommonUtil.getRandomInt(3) ) {
            case 0 -> decorated = new EnragedEnemyDecorator(base, 10, 3);
            case 1 -> decorated = new VampiricEnemyDecorator((PhysicalAttacker) base, 0.2f);
            default -> decorated = new CamouflageEnemyDecorator(base, 0.3f);
        }

        // 3) Place the decorated version on the map, but track the raw base in your list
        GameEntity entityView = (GameEntity) decorated;
        enemies.add(base);               // keep raw Enemy in your world list
        map.addEntity(pos, entityView);  // show the decorator on‐map

        // 4) Return the raw Enemy so callers never see a decorator
        return base;
    }

    public boolean spawnWall(Position pos){
        Wall wall = new Wall();
        wall.setPosition(pos);
        items.add(wall);
        map.addEntity(pos, wall);
        return map.isOccupied(pos);
    }

    public boolean spawnPotion(Position pos){
        int roll = CommonUtil.getRandomInt(5);
        if (roll == 0) {
            PowerPotion potion = new PowerPotion();
            potion.setPosition(pos);
            items.add(potion);
            map.addEntity(pos, potion);
        } else {
            Potion potion = new Potion();
            potion.setPosition(pos);
            items.add(potion);
            map.addEntity(pos, potion);
        }
        return map.isOccupied(pos);
    }

    public boolean FillMap() {
        map = GameMap.getInstance();
        int mapSize = map.getMapSize();
        Position position = new Position();
        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                position.updatePosition(i, j);
                if (!map.isOccupied(position)) {
                    spawnEntity(position);
                }
            }
        }
        return true;
    }

    public void printEnemies() {
        for (int i = 0; i < enemies.size(); i++) {
            System.out.println(enemies.get(i).toString());
        }
    }

    public void removeEnemy(Position position) {
        Iterator<Enemy> it = enemies.iterator();
        while (it.hasNext()) {
            if (it.next().getPosition().equals(position)) {
                it.remove();
                break;
            }
        }
    }

    public void removeItem(Position position) {
        Iterator<GameItem> it = items.iterator();
        while (it.hasNext()) {
            if (it.next().getPosition().equals(position)) {
                it.remove();
            }
        }
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<GameItem> getItems() {
        return items;
    }

    public boolean spawnTreasure(Enemy enemy) {
        if (enemy == null) return false;
        Position pos = enemy.getPosition();
        Treasure treasure = new Treasure(enemy.getLoot());
        treasure.setPosition(pos);
        treasure.setVisible(true);
        return map.addEntity(pos, treasure);
    }

    public void DropItem(Position position, GameItem item){
        map.clearEntitiesAt(position);
        item.setPosition(position);
        item.setVisible(true);
        items.add(item);
        map.addEntity(position, item);
    }

    // ─────────────────────────── Memento hooks ───────────────────────────

    public GameStateMemento saveState() {
        // FIX: use the static factory per the new API
        return GameStateMemento.capture(this);
    }

    public void restoreState(GameStateMemento m) {
        if (m == null) return;

        // 1) Restore model objects
        PlayerCharacter p = m.getPlayerSnapshot();
        players.clear();
        players.add(p);

        enemies.clear();
        enemies.addAll(m.getEnemiesSnapshot());

        items.clear();
        items.addAll(m.getItemsSnapshot());

        // 2) Wipe the entire map grid
        GameMap map = GameMap.getInstance();
        map.clearAllEntities();

        // 3) Re-add player, enemies, and items to the map
        if (p != null) {
            map.addEntity(p.getPosition(), p);
        }
        for (Enemy e : enemies) {
            map.addEntity(e.getPosition(), e);
        }
        for (GameItem it : items) {
            map.addEntity(it.getPosition(), it);
        }

        // 4) Restore fog-of-war / revealed tiles (also flips each entity.visible)
        boolean[][] vis = m.getRevealedTiles();
        int size = vis.length;
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (vis[r][c]) {
                    map.revealTile(r, c);
                } else {
                    map.hideTile(r, c);
                }
            }
        }
    }
}
