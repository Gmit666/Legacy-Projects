package game.characters;

import game.Driver.CommonUtil;
import game.combat.*;
import game.core.GameEntity;
import game.gui.SoundManager;
import game.map.Position;

public class Dragon extends Enemy implements PhysicalAttacker, MeleeFighter , RangedFighter , MagicAttacker {
    private MagicElement element;

    public Dragon()
    {
        super();
        MagicElement[] elements = MagicElement.values();
        this.element = elements[CommonUtil.getRandomInt(elements.length)];
    }

    @Override
    public double calculateMagicDamage(Combatant target) {

        return CommonUtil.calculateMagicDamage(this, target);
    }

    @Override
    public void castSpell(Combatant target) {

        fightRanged(target);
    }

    @Override
    public MagicElement getElement() {
        return this.element;
    }

    @Override
    public boolean isElementStrongerThan(MagicAttacker other) {

        return CommonUtil.isElementStrongerThan(this, other);
    }

    @Override
    public void fightClose(Combatant target) {
        SoundManager.playSound("Dragon_Hit.wav");
        CommonUtil.fightClose(this,target);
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
            if(isInRange(this.getPosition(),entityTarget.getPosition()))
            {
                fightRanged(target);
            }
        }

    }

    @Override
    public boolean isCriticalHit() {
        return CommonUtil.isCriticalHit(10);
    }

    @Override
    public void fightRanged(Combatant target) {
        SoundManager.playSound("Dragon_Hit.wav");
        CommonUtil.fightRangedMagic(this, target);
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
        return "D";
    }
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                super.toString().substring(super.toString().indexOf('{') + 1, super.toString().length() - 1) +
                "}";
    }


    public Dragon copy() {
        // 1) New instance
        Dragon copy = new Dragon();
        // 2) Copy base stats
        copy.setHealth(this.getHealth());
        copy.setPower(this.getPower());
        // 3) Copy the element field
        copy.element = this.element;
        // 4) Copy position
        Position orig = this.getPosition();
        copy.setPosition(new Position(orig.getRow(), orig.getCol()));
        // 5) (Optional) Copy inventory if enemies have one:
        // for (GameItem gi : this.getInventory().getItems()) {
        //     copy.getInventory().addItem(gi);
        // }
        return copy;
    }
}
