package game.characters;

import game.Driver.CommonUtil;
import game.combat.Combatant;
import game.combat.MagicAttacker;
import game.combat.MeleeFighter;
import game.combat.PhysicalAttacker;
import game.gui.SoundManager;
import game.map.Position;

public class Orc extends Enemy implements PhysicalAttacker, MeleeFighter {
    /**
     * Magic resistance.
     */
    private double resistance;


    public Orc()
    {
        super();
        resistance = (float) CommonUtil.getRandomInt(51)/100;
    }
    public int fightRanged()//Throw boulder
    {
        return (int)(this.getPower()/ 1.5);
    }
    @Override
    public boolean receiveDamage(int amount, Combatant source)
    {
        int originalHealth = this.getHealth();
        if(source instanceof MagicAttacker)
        {
            amount = (int)(amount*(1 - this.resistance));
        }
        this.setHealth(this.getHealth() - amount);
        return originalHealth < this.getHealth();

    }

    @Override
    public void fightClose(Combatant target) {
        SoundManager.playSound("Orc_Hit.wav");
        CommonUtil.fightClose(this,target);
    }

    @Override
    public boolean isInMeleeRange(Position self, Position target) {
        return CommonUtil.isInMeleeRange(self,target);
    }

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

        return "O";
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                super.toString().substring(super.toString().indexOf('{') + 1, super.toString().length() - 1) +
                "}";
    }
    @Override
    public Orc copy() {
        // 1) New instance
        Orc copy = new Orc();
        // 2) Copy health & power
        copy.setHealth(this.getHealth());
        copy.setPower(this.getPower());
        // 3) Copy the resistance field
        copy.resistance = this.resistance;
        // 4) Copy position
        Position orig = this.getPosition();
        copy.setPosition(new Position(orig.getRow(), orig.getCol()));
        return copy;
    }

}
