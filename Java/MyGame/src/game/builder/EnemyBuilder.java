package game.builder;

import java.util.Random;
import game.characters.Goblin;
import game.characters.Orc;
import game.characters.Dragon;
import game.characters.Enemy;   // your common base class

public class EnemyBuilder {
    private final String type;
    private int health;
    private int power;

    private static final Random RAND = new Random();

    public EnemyBuilder(String type) {
        this.type = type;
        Enemy temp;
        switch (type) {
            case "Goblin":  temp = new Goblin();  break;
            case "Orc":     temp = new Orc();     break;
            case "Dragon":  temp = new Dragon();  break;
            default: throw new IllegalArgumentException("Unknown enemy type: " + type);
        }
        int defHp  = temp.getHealth();
        int defPow = temp.getPower();
        this.health = defHp  + RAND.nextInt(5) - 2;
        this.power  = defPow + RAND.nextInt(5) - 2;
    }

    public EnemyBuilder withHealth(int h) {
        this.health = h;
        return this;
    }
    public EnemyBuilder withPower(int p) {
        this.power = p;
        return this;
    }

    public Enemy build() {
        Enemy e;
        switch (type) {
            case "Goblin":  e = new Goblin();  break;
            case "Orc":     e = new Orc();     break;
            case "Dragon":  e = new Dragon();  break;
            default: throw new IllegalStateException("Unknown enemy type: " + type);
        }
        e.setHealth(health);
        e.setPower(power);
        return e;
    }
}
