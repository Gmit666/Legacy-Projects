package game.characters;

import game.Driver.CommonUtil;
import game.combat.Combatant;
import game.core.GameEntity;
import game.map.Position;

public abstract class AbstractCharacter implements GameEntity, Combatant {
    private Position position;
    private int health;
    private int power;
    private double evasionChance;
    private boolean visible;
    private int MaxHealth;

    public AbstractCharacter()
    {
        health = 100;
        MaxHealth = 100;
        evasionChance = 0.25;
        power = CommonUtil.getRandomInt(11) + 4;
        position = new Position();
        visible = false;
    }
    public boolean isVisible() {
        return visible;
    }
    public int getHealth() {
        return health;
    }
    public boolean setHealth(int value) {
        int originalHealth = health;
        health = value;
        if(health == value)
            return true;
        return false;
    }
    public double getEvasionChance() {
        return evasionChance;
    }
    public void setEvasionChance(double value) {
        evasionChance = value;
    }

    @Override
    public Position getPosition() {
        return position;
    }
    public Position setPosition(Position c){
        return position = c;
    }
    public boolean tryEvade()
    {
        int random = CommonUtil.getRandomInt(101);
        if(random >= 75)
        {
            return true;
        }
        return false;
    }
    public boolean receiveDamage(int amount, Combatant source)
    {
        int originalHealth = health;
        health -= amount;
        return originalHealth < health;

    }
    public boolean isDead()
    {
        if(health <= 0)
            return true;
        return false;
    }
    public boolean heal(int amount)
    {
        int originalHealth = health;
        health = Math.min((health + amount), 100);
        return originalHealth < health;
    }
    public int getPower()
    {
        return power;
    }

    public boolean UpdatePower(int amount)
    {
        int originalpower = power;
        power +=amount;
        return power > originalpower;
    }

    @Override
    public void setVisible(boolean visible) {
        this.visible = visible;
    }
    @Override
    public String toString() {
        return "health = " + health +
                ", power = " + power +
                ", evasionChance = " + evasionChance +
                ", position = " + position;
    }
    public int getMaxHealth(){
        return this.MaxHealth;
    }
    protected void setMaxHealth(int maxHealth){
        this.MaxHealth = maxHealth;
    }

    public void setPower(int power){
        this.power = power;
    }

}
