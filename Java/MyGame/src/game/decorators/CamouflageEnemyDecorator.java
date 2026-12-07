package game.decorators;

import game.combat.Combatant;
import game.core.GameEntity;
import game.characters.PlayerCharacter;
import game.engine.GameWorld;
import game.map.GameMap;
import game.map.Position;

/**
 * Enemy is invisible (no symbol) until the player comes within
 * a certain fraction of the map’s size.
 */
public class CamouflageEnemyDecorator extends CombatantDecorator {
    private final float revealFraction;

    public CamouflageEnemyDecorator(Combatant inner, float revealFraction) {
        super(inner);
        this.revealFraction = revealFraction;
    }

    @Override
    public String getDisplaySymbol() {
        // Underlying entity must also implement GameEntity
        GameEntity entity = (GameEntity) inner;

        // current player position
        PlayerCharacter player = GameWorld.getInstance().getPlayer();
        Position pPos = player.getPosition();

        // enemy position
        Position ePos = entity.getPosition();

        int distance  = pPos.distanceTo(ePos);
        int threshold = (int)(GameMap.getInstance().getMapSize() * revealFraction);

        // reveal symbol only when within threshold
        if (distance <= threshold) {
            return entity.getDisplaySymbol();
        } else {
            return "";
        }
    }
}
