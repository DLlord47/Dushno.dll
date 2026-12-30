package dushno.content;

import mindustry.content.*;
import mindustry.type.StatusEffect;

public class DushnoStatusEffects{
    /** Status applied by surge-alloy ammunition of the ported turrets (former old-mod `surge-charge` JSON status). */
    public static StatusEffect surgeCharge;

    public static void load(){
        surgeCharge = new StatusEffect("surge-charge"){{
            reloadMultiplier = 0.8f;
            speedMultiplier = 0.8f;
            effectChance = 0.5f;
            damage = 0.7f;
            transitionDamage = 1f;
            effect = Fx.absorb;

            init(() -> {
                affinities.add(StatusEffects.wet);
                affinities.add(StatusEffects.shocked);
            });
        }};
    }
}
