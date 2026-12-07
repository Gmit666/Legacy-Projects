package Core;

import Interfaces.Damageable;
import Interfaces.Fightable;
import Interfaces.Moveable;

public abstract class Entity extends Thread implements Moveable, Fightable, Damageable {
    private int health;
    private int strength;
    private Position position;

    public Entity(int health, int strength, Position position) {
        this.health = health;
        this.strength = strength;
        this.position = position;
    }

    public int getHealth() {
        return health;
    }
    public void setHealth(int health) {
        this.health = health;
    }
    public int getStrength() {
        return strength;
    }
    public void setStrength(int strength) {
        this.strength = strength;
    }
    public Position getPosition() {
        return position;
    }
    public void setPosition(Position position) {
        this.position = position;
    }

    @Override
    public void run() {
        super.start();
    }

    @Override
    public void move(Position target) {
        if(this.position.equals(target)) {
            return;
            //Add other behavior later
        }
        if( position.Delta(target) > 1){
            return;
        }
        this.position = target;
    }
}
