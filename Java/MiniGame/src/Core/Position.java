package Core;

public class Position {
    private int x;
    private int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public boolean equals(Position position) {
        return this.x == position.x && this.y == position.y;
    }

    public int Delta(Position p) {
        return Math.abs(this.x - p.x) + Math.abs(this.y - p.y);
    }
}
