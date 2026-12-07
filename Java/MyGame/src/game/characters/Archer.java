package game.characters;

import game.Driver.CommonUtil;
import game.combat.Combatant;
import game.combat.PhysicalAttacker;
import game.combat.RangedFighter;
import game.gui.Messages;
import game.gui.SoundManager;
import game.items.GameItem;
import game.map.Position;

import java.util.ArrayList;
import java.util.Random;

public class Archer extends PlayerCharacter implements PhysicalAttacker, RangedFighter {
    private double accuracy;

    public Archer(String name) {
        super(name);
        this.accuracy = new Random().nextDouble(0.81);
    }
    public double calculateEvasionChance(Enemy target) {
        double NewEvasionChance = target.getEvasionChance() * (1 - this.accuracy);
        return NewEvasionChance;
    }
    @Override
    public void attack(Combatant target) {

        fightRanged(target);
    }

    @Override
    public boolean isCriticalHit() {
        return CommonUtil.isCriticalHit(10);
    }

    @Override
    public void fightRanged(Combatant target) {
        if (target instanceof Enemy entityTarget) {
            if (isInRange(this.getPosition(), entityTarget.getPosition())) {
                int damage = this.getPower();
                if(isCriticalHit())
                {
                    damage *= 1.5;
                }
                Messages.showAttackHit(this,damage);
                SoundManager.playSound("Arrow_Hit.wav");
                target.receiveDamage(damage, this);
            }
        }
    }

    @Override
    public int getRange() {
        return 2;
    }

    @Override
    public boolean isInRange(Position self, Position target) {
        return CommonUtil.isInRange(self, target, getRange());
    }
    @Override
    public String getDisplaySymbol() {
        return "Ar";
    }
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                super.toString().substring(super.toString().indexOf('{') + 1, super.toString().length() - 1) +
                ", accuracy = " + accuracy +
                "}";
    }
    public double getAccuracy() {
        return accuracy;
    }
    public void setAccuracy(double accuracy) {
        this.accuracy = accuracy;
    }

    @Override
    public Archer copy() {
        // 1) New instance with same name
        Archer copy = new Archer(this.getName());
        // 2) Copy stats
        copy.setHealth(this.getHealth());
        copy.setPower(this.getPower());
        copy.setAccuracy(this.getAccuracy());
        // 3) Copy position
        Position orig = this.getPosition();
        copy.setPosition(new Position(orig.getRow(), orig.getCol()));
        // 4) Copy inventory items
        for (GameItem gi : this.getInventory().getItems()) {
            copy.getInventory().addItem(gi);
        }
        return copy;
    }



}
