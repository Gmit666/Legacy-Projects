package game.characters;

import game.Driver.CommonUtil;
import game.combat.Combatant;
import game.combat.MagicAttacker;
import game.combat.RangedFighter;
import game.combat.MagicElement;
import game.gui.SoundManager;
import game.items.GameItem;
import game.map.Position;

public class Mage extends PlayerCharacter implements MagicAttacker, RangedFighter {
    private MagicElement element;

    public Mage(String name) {
        super(name);
        MagicElement[] elements = MagicElement.values();
        this.element = elements[CommonUtil.getRandomInt(elements.length)];
    }

    public boolean changeElement(MagicElement element){
        if(this.element != element)
        {
            this.element = element;
            return true;
        }
        return false;
    }

    @Override
    public double calculateMagicDamage(Combatant target) {
        return CommonUtil.calculateMagicDamage(this, target);
    }

//    public double calculateMagicDamage(Combatant target) {
//        double dmg = this.getPower() * 1.5;
//        if(target instanceof MagicAttacker entityTarget) {
//            if(isElementStrongerThan(entityTarget))
//            {
//                dmg *= 1.2;
//            }
//            if(CharactersUtil.isElementStrongerThan(entityTarget, this))
//            {
//                dmg *= 0.8;
//            }
//        }
//        return dmg;
//    }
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
    public void fightRanged(Combatant target) {

        CommonUtil.fightRangedMagic(this, target);
        SoundManager.playSound("Mage_Hit.wav");
    }

//    public void fightRangedMagic(Combatant target) {
//        if(target instanceof GameEntity enemyEntity)
//        {
//            if(isInRange(this.getPosition(),enemyEntity.getPosition()))
//            {
//                double dmg = calculateMagicDamage(target);
//                receiveDamage((int) dmg, this);
//            }
//        }
//    }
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
        return "Mg";
    }
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
                super.toString().substring(super.toString().indexOf('{') + 1, super.toString().length() - 1) +
                ", Element=" + getElement() +
                "}";
    }
    @Override
    public Mage copy() {
        // 1) Construct new Mage with same name
        Mage copy = new Mage(this.getName());
        // 2) Copy base stats
        copy.setHealth(this.getHealth());
        copy.setPower(this.getPower());
        // 3) Copy the MagicElement field directly
        copy.element = this.element;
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
