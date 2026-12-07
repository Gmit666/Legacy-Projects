package game.map;

import game.Driver.CommonUtil;
import game.core.GameEntity;
import game.map.GameMap;

import java.util.Objects;

public class Position {
    private int row, col;

    public Position(int x, int y) {
        row = x;
        col = y;
    }
    public Position()
    {
        row = col = 0;
    }

    public int distanceTo(Position other)
    {
        return Math.abs(this.row - other.row) + Math.abs(this.col - other.col);
    }
    boolean equals(Position other)
    {
        if(this.row == other.row && this.col == other.col)
            return true;
        return false;
    }

    public boolean updatePosition(int x,int y)
    {
        if(x >= 0 && y >= 0 && x < GameMap.getInstance().getMapSize() && y < GameMap.getInstance().getMapSize())
        {
            row = x;
            col = y;
            return true;
        }
        return false;
    }
    public boolean isInBounds()
    {
        return row >= 0 && col >= 0 && row < GameMap.getInstance().getMapSize() && col < GameMap.getInstance().getMapSize();
    }
    public int getRow() {
        return row;
    }
    public int getCol() {
        return col;
    }


    @Override
    public String toString() {
        return "row = " + row + ", col = " + col;
    }

//    @Override
//    public boolean equals(Object obj) {
//        if (this == obj) return true;
//        if (obj == null || getClass() != obj.getClass()) return false;
//        Position position = (Position) obj;
//        return row == position.row && col == position.col;
//    }
    public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Position)) return false;
    Position other = (Position) o;
    return this.row == other.row
            && this.col == other.col;
    }

    @Override
    public int hashCode() {

        return Objects.hash(row, col); // row and col should uniquely identify a position
    }
    public boolean MoveTowards(Position other)
    {
        if(this.distanceTo(other) == 1 && GameMap.getInstance().isOccupied(other) == false && other.isInBounds())
        {
            this.updatePosition(other.row, other.col);
            return true;
        }
        return false;
    }

}
