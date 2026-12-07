package game.characters;

import game.Driver.CommonUtil;
import game.combat.Combatant;
import game.combat.MeleeFighter;
import game.combat.PhysicalAttacker;
import game.core.GameEntity;
import game.gui.SoundManager;
import game.map.Position;

public class Goblin extends Enemy implements PhysicalAttacker, MeleeFighter {
    private int agility;

    public Goblin()
    {
        super();
        agility = CommonUtil.getRandomInt(81);
    }

    @Override
    public boolean tryEvade() {
        double evasion = Math.min(0.8,(float)this.agility/100);
        int random = CommonUtil.getRandomInt(100);
        if(evasion * 100 >= random)
        {
            return true;
        }
        return false;
    }

    @Override
    public void fightClose(Combatant target) {
        CommonUtil.fightClose(this,target);
        SoundManager.playSound("Goblin_Laugh.wav");

    }

    @Override
    public boolean isInMeleeRange(Position self, Position target) {
        return CommonUtil.isInMeleeRange(self,target);
    }

    @Override
    public void attack(Combatant target) {
        if(target instanceof GameEntity entityTarget)
        {
            if(isInMeleeRange(this.getPosition(),entityTarget.getPosition()))
            {
                fightClose(target);
            }
            else{

            }
        }

    }

    @Override
    public boolean isCriticalHit() {
        return CommonUtil.isCriticalHit(10);
    }
    public int fightRanged()//Throw rock
    {
      return (int)(this.getPower()/2);
    }
    @Override
    public String getDisplaySymbol() {
        return "G";
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                super.toString().substring(super.toString().indexOf('{') + 1, super.toString().length() - 1) +
                "}";
    }
    @Override
    public Goblin copy() {
        // 1) Create a new Goblin
        Goblin copy = new Goblin();
        // 2) Copy health & power
        copy.setHealth(this.getHealth());
        copy.setPower(this.getPower());
        // 3) Copy the agility field
        copy.agility = this.agility;
        // 4) Copy position
        Position orig = this.getPosition();
        copy.setPosition(new Position(orig.getRow(), orig.getCol()));
        // 5) (Enemies have no inventory by default—skip that)
        return copy;
    }
}
