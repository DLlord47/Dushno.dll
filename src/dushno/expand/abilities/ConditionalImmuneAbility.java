package dushno.expand.abilities;

import arc.struct.Seq;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Unit;
import mindustry.type.StatusEffect;

public class ConditionalImmuneAbility
extends Ability {
    public Seq<StatusEffect> immunities = new Seq();
    public boolean playerImmune = true;

    public ConditionalImmuneAbility() {
        this.display = false;
    }

    public void update(Unit u) {
        if (this.playerImmune && u.isPlayer()) {
            for (StatusEffect effect : this.immunities) {
                if (!u.hasEffect(effect)) continue;
                u.unapply(effect);
            }
        }
    }
}
