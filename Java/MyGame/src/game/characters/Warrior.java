package game.characters;

import game.Driver.CommonUtil;
import game.combat.Combatant;
import game.combat.MeleeFighter;
import game.combat.PhysicalAttacker;
import game.gui.SoundManager;
import game.items.GameItem;
import game.map.Position;
import java.lang.Math;
import java.util.Random;

public class Warrior extends PlayerCharacter implements PhysicalAttacker, MeleeFighter {
    private int defence;

    public Warrior(String name) {
        super(name);
        this.defence = new Random().nextInt(121);
    }
    public int getDefence() {
        return defence;
    }
    public void setDefence(int defence) {
        this.defence = defence;
    }
    public boolean receiveDamage(int amount, Combatant source){
        int health = getHealth();
        int dmg;
        if(tryEvade() == false)
        {
            dmg = calculateDamage(amount);
            health -= dmg;
        }
        return setHealth(health);
    }

    public int calculateDamage(int amount) {
        int dmg = (int) (amount *(1 -Math.min(0.6,(float)getDefence()/200)));
        return dmg;
    }


    @Override
    public void fightClose(Combatant target) {
        CommonUtil.fightClose(this,target);
        SoundManager.playSound("Warrior_Hit.wav");

    }
//    public void fightClose(Combatant target) {
//        if (target instanceof GameEntity entityTarget) {
//            if (isInMeleeRange(this.getPosition(), entityTarget.getPosition())) {
//                int damage = this.getPower();
//                target.receiveDamage(damage, this);
//            } else {
//                System.out.println("Target is out of melee range.");
//            }
//        }
//    }

    @Override
    public boolean isInMeleeRange(Position self, Position target) {
        return CommonUtil.isInMeleeRange(self,target);
    }
//    public boolean isInMeleeRange(Position self, Position target) {
//        int distance = getPosition().distanceTo(target);
//        return distance == 1;
//    }

    @Override
    public void attack(Combatant target) {
        fightClose(target);
    }

    @Override
    public boolean isCriticalHit() {
        return CommonUtil.isCriticalHit(10);
    }

    @Override
    public String getDisplaySymbol() {
        return "Wr";
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                super.toString().substring(super.toString().indexOf('{') + 1, super.toString().length() - 1) +
                "}";
    }
    @Override
    public Warrior copy() {
        // 1) New instance with same name
        Warrior copy = new Warrior(this.getName());
        // 2) Copy base stats
        copy.setHealth(this.getHealth());
        copy.setPower(this.getPower());
        // 3) Copy the defence field
        copy.setDefence(this.getDefence());
        // 4) Copy position
        Position orig = this.getPosition();
        copy.setPosition(new Position(orig.getRow(), orig.getCol()));
        // 5) Copy inventory contents
        for (GameItem gi : this.getInventory().getItems()) {
            copy.getInventory().addItem(gi);
        }
        return copy;
    }

}
