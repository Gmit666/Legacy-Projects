package ecosystem.core;

import java.util.Objects;

/**
 * Represents a row and column location inside the simulation grid.
 */
public class Position {

    private int row;
    private int col;

    /**
     * Creates a new Position instance.
     */
    public Position() {
        this.row = 0;
        this.col = 0;
    }

    /**
     * Creates a new Position instance.
     * @param row value used by this operation
     * @param col value used by this operation
     */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * Returns the row value.
     * @return result of the operation
     */
    public int getRow() {
        return row;
    }

    /**
     * Returns the column value.
     * @return result of the operation
     */
    public int getCol() {
        return col;
    }

    /**
     * Updates the row value.
     * @param row value used by this operation
     */
    public void setRow(int row) {
        this.row = row;
    }

    /**
     * Updates the column value.
     * @param col value used by this operation
     */
    public void setCol(int col) {
        this.col = col;
    }

    /**
     * Returns a new position moved by the given offset.
     * @param dRow value used by this operation
     * @param dCol value used by this operation
     * @return result of the operation
     */
    public Position move(int dRow, int dCol) {
        return new Position(
                row + dRow,
                col + dCol
        );
    }

    /**
     * Returns the Manhattan distance to another position.
     * @param other value used by this operation
     * @return result of the operation
     */
    public int distanceTo(Position other) {
        return Math.abs(this.row - other.row)
                + Math.abs(this.col - other.col);
    }

    /**
     * Returns a readable description.
     * @return result of the operation
     */
    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }

    /**
     * Compares this object with another object.
     * @param o value used by this operation
     * @return result of the operation
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Position position = (Position) o;

        return row == position.row &&
                col == position.col;
    }

    /**
     * Returns the identity hash code.
     * @return result of the operation
     */
    @Override
    public int hashCode() {
        return Objects.hash(row, col);
    }


}
