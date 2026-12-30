package dushno.world.blocks;

import mindustry.gen.Building;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.BuildVisibility;
import mindustry.content.Fx;
import mindustry.gen.Sounds;
import dushno.content.DushnoRadiation;

/**
 * Debris left by a destroyed reactor.
 * While the local meltdown radiation is strong it cannot be broken or replaced;
 * once the field has decayed below the threshold it can be broken and built over.
 */
public class RadioactiveWreck extends Block{
    public RadioactiveWreck(String name){
        super(name);
        size = 1;
        health = 250;
        update = false;
        solid = false;
        hasItems = false;
        hasPower = false;
        hasLiquids = false;
        breakable = true;
        destructible = true;
        rebuildable = false;
        destroySound = Sounds.none;
        destroyEffect = Fx.none;
        requirements(mindustry.type.Category.effect, BuildVisibility.hidden, ItemStack.with());
    }

    @Override
    public boolean canBreak(Tile tile){
        return DushnoRadiation.wreckBreakable(tile);
    }

    public class RadioactiveWreckBuild extends Building{
        @Override
        public boolean canBeReplaced(Block other){
            return DushnoRadiation.wreckBreakable(tile);
        }
    }
}
