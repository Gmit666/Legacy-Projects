package game.combat;

public enum MagicElement {
    FIRE,
    ICE,
    LIGHTNING,
    ACID;

    public boolean isStrongerThan(MagicElement other){
        return false;
    }
}
