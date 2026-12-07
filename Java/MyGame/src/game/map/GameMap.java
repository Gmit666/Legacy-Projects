package game.map;

import game.Driver.CommonUtil;
import game.characters.Enemy;
import game.core.GameEntity;
import game.items.Wall;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameMap {
    private Map<Position, List<GameEntity>> grid;
    private static GameMap instance;
    private int mapSize;
    private boolean[][] revealed;

    public static GameMap Initialize(int mapSize) {
        if (instance == null) {
            instance = new GameMap(mapSize);
        }
        return instance;
    }

    public static GameMap getInstance() {
        return instance;
    }

    public static void reset() {
        instance = null;
    }

    private GameMap(int mapSize) {
        setMapSize(mapSize);
        grid = new HashMap<>();
        for (int x = 0; x < mapSize; x++) {
            for (int y = 0; y < mapSize; y++) {
                Position pos = new Position(x, y);
                grid.put(pos, new ArrayList<>());
            }
        }
        // initialize revealed flags
        this.revealed = new boolean[mapSize][mapSize];
    }

    public void revealEntitiesAround(Position center, int range) {
        int size = mapSize;
        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -range; dy <= range; dy++) {
                int newX = center.getRow() + dx;
                int newY = center.getCol() + dy;
                if (newX < 0 || newY < 0 || newX >= size || newY >= size)
                    continue;
                // mark this tile as revealed
                revealed[newX][newY] = true;
                Position checkPos = new Position(newX, newY);
                List<GameEntity> entities = grid.get(checkPos);
                if (entities != null) {
                    for (GameEntity entity : entities) {
                        entity.setVisible(true);
                    }
                }
            }
        }
    }

    private void setMapSize(int mapSize) {
        this.mapSize = mapSize;
    }

    public boolean isOccupied(Position pos) {
        List<GameEntity> entities = grid.get(pos);
        return entities != null && !entities.isEmpty();
    }

    public GameEntity getEntityAt(Position pos) {
        List<GameEntity> list = grid.get(pos);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    public int getMapSize() {
        return mapSize;
    }

    public Position getRandomEmptyPosition() {
        Position pos;
        int size = getMapSize();
        do {
            int x = CommonUtil.getRandomInt(size);
            int y = CommonUtil.getRandomInt(size);
            pos = new Position(x, y);
        } while (isOccupied(pos));
        return pos;
    }

    public Object getEntityType(Position pos) {
        List<GameEntity> entities = grid.get(pos);
        if (entities != null && !entities.isEmpty()) {
            return entities.get(0).getClass();
        }
        return null;
    }

    public boolean addEntity(Position pos, GameEntity entity) {
        Position key = new Position(pos.getRow(), pos.getCol());
        entity.setPosition(new Position(key.getRow(), key.getCol()));
        List<GameEntity> list = grid.computeIfAbsent(key, k -> new ArrayList<>());
        list.add(entity);
        return true;
    }

    public boolean clearEntitiesAt(Position pos) {
        List<GameEntity> list = grid.get(pos);
        if (list == null) return false;
        list.clear();
        return true;
    }

    public boolean removeEntity(Position pos, GameEntity entity) {
        List<GameEntity> list = grid.get(pos);
        if (list != null) {
            return list.remove(entity);
        }
        return false;
    }

    public void printMap() {
        int size = getMapSize();
        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                Position pos = new Position(row, col);
                List<GameEntity> entities = grid.get(pos);
                String symbol = ". ";
                if (entities != null && !entities.isEmpty()) {
                    GameEntity entity = entities.get(0);
                    if (entity.isVisible()) {
                        symbol = entity.getDisplaySymbol();
                    }
                }
                System.out.printf("%-2s", symbol);
            }
            System.out.println();
        }
    }

    public boolean canMoveTo(Position pos) {
        int size = getMapSize();
        if (pos.getRow() < 0 || pos.getCol() < 0
                || pos.getRow() >= size || pos.getCol() >= size) {
            return false;
        }
        List<GameEntity> entities = grid.get(pos);
        if (entities != null) {
            for (GameEntity entity : entities) {
                if (entity instanceof Wall) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean hasEnemy(Position pos) {
        int size = getMapSize();
        if (pos.getRow() < 0 || pos.getCol() < 0
                || pos.getRow() >= size || pos.getCol() >= size) {
            return false;
        }
        List<GameEntity> entities = grid.get(pos);
        if (entities != null) {
            for (GameEntity entity : entities) {
                if (entity instanceof Enemy) {
                    return true;
                }
            }
        }
        return false;
    }

    public Position calculatePosition(int num, Position entityPos) {
        int x = entityPos.getRow();
        int y = entityPos.getCol();
        Position pos;
        switch (num) {
            case 1: pos = new Position(x - 1, y); break;
            case 2: pos = new Position(x + 1, y); break;
            case 3: pos = new Position(x, y - 1); break;
            case 4: pos = new Position(x, y + 1); break;
            default: return null;
        }
        return canMoveTo(pos) ? pos : null;
    }

    public void updateEntityPosition(GameEntity entity, Position newPos) {
        Position currentPos = entity.getPosition();
        List<GameEntity> currentEntities = grid.get(currentPos);
        if (currentEntities != null) {
            currentEntities.remove(entity);
        }
        entity.setPosition(newPos);
        List<GameEntity> newEntities = grid.get(newPos);
        if (newEntities == null) {
            newEntities = new ArrayList<>();
            grid.put(newPos, newEntities);
        }
        newEntities.add(entity);
    }

    /** Reveal a single tile and all entities on it */
    public void revealTile(int row, int col) {
        if (row<0 || col<0 || row>=mapSize || col>=mapSize) return;
        revealed[row][col] = true;
        Position pos = new Position(row, col);
        List<GameEntity> list = grid.get(pos);
        if (list != null) {
            for (GameEntity e : list) {
                e.setVisible(true);
            }
        }
    }

    /** Hide a single tile and all entities on it */
    public void hideTile(int row, int col) {
        if (row<0 || col<0 || row>=mapSize || col>=mapSize) return;
        revealed[row][col] = false;
        Position pos = new Position(row, col);
        List<GameEntity> list = grid.get(pos);
        if (list != null) {
            for (GameEntity e : list) {
                e.setVisible(false);
            }
        }
    }

    /** Returns true if the tile at (row,col) has been revealed */
    public boolean isRevealed(int row, int col) {
        return revealed[row][col];
    }

    /** Convenience overload */
    public boolean isRevealed(Position pos) {
        return isRevealed(pos.getRow(), pos.getCol());
    }

    /** Remove every entity from every cell on the map */
    public void clearAllEntities() {
        for (List<GameEntity> bucket : grid.values()) {
            bucket.clear();
        }
    }
}
