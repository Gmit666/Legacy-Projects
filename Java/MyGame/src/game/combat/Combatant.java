package game.combat;

public interface Combatant {
    int getHealth();
    boolean setHealth(int value);
    boolean receiveDamage(int amount, Combatant source);
    boolean heal(int amount);
    boolean isDead();
    int getPower();
    boolean tryEvade();
    int getMaxHealth();
}
