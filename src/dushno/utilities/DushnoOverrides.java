package dushno.utilities;

import arc.util.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.Block;
import mindustry.world.blocks.production.Separator;
import mindustry.world.consumers.Consume;
import mindustry.world.consumers.ConsumeItems;

import dushno.content.DushnoItems;

public class DushnoOverrides{
    public static void apply(){
        Log.infoTag("[Dushno.dll]", "Applying content overrides...");

        // Vanilla Disassembler: thorium -> uranium-238 in results and build cost, small chance of gold.
        if(Blocks.disassembler instanceof Separator){
            ((Separator)Blocks.disassembler).results = ItemStack.with(
                Items.sand, 8,
                Items.graphite, 4,
                Items.titanium, 4,
                DushnoItems.uranium238, 4,
                DushnoItems.gold, 1
            );
        }
        replaceRequirement(Blocks.disassembler, Items.thorium, DushnoItems.uranium238);

        // Vanilla Separator (slag processing, available after titanium): small chance of gold.
        if(Blocks.separator instanceof Separator){
            ((Separator)Blocks.separator).results = ItemStack.with(
                Items.copper, 5,
                Items.lead, 3,
                Items.graphite, 2,
                Items.titanium, 2,
                DushnoItems.gold, 1
            );
        }

        // Vanilla Surge Smelter: thorium is an endgame resource. Replace its build cost:
        // silicon 80, lead 80, plastanium 40 (instead of titanium) and aluminium alloy 50.
        if(Blocks.surgeSmelter != null){
            Blocks.surgeSmelter.requirements = ItemStack.with(
                Items.silicon, 80,
                Items.lead, 80,
                Items.plastanium, 40,
                DushnoItems.aluminiumAlloy, 50
            );
        }

        // Vanilla armored conveyor: thorium -> uranium-238 in build cost.
        replaceRequirement(Blocks.armoredConveyor, Items.thorium, DushnoItems.uranium238);

        // Vanilla T3-T5 reconstructors: thorium in build costs -> uranium (T3: U-238, T4/T5: U-235).
        replaceRequirement(Blocks.multiplicativeReconstructor, Items.thorium, DushnoItems.uranium238);
        replaceRequirement(Blocks.exponentialReconstructor, Items.thorium, DushnoItems.uranium235);
        replaceRequirement(Blocks.tetrativeReconstructor, Items.thorium, DushnoItems.uranium235);

        // Vanilla Phase Weaver: consumes uranium-235 instead of thorium; build cost thorium -> uranium-238.
        for(Consume cons : Blocks.phaseWeaver.consumers){
            if(cons instanceof ConsumeItems){
                ConsumeItems ci = (ConsumeItems)cons;
                for(int i = 0; i < ci.items.length; i++){
                    if(ci.items[i].item == Items.thorium){
                        ci.items[i] = new ItemStack(DushnoItems.uranium235, ci.items[i].amount);
                        Blocks.phaseWeaver.itemFilter[Items.thorium.id] = false;
                        Blocks.phaseWeaver.itemFilter[DushnoItems.uranium235.id] = true;
                    }
                }
            }
        }
        replaceRequirement(Blocks.phaseWeaver, Items.thorium, DushnoItems.uranium238);

        Log.infoTag("[Dushno.dll]", "Content overrides finished!");
    }

    private static void replaceRequirement(Block block, Item from, Item to){
        if(block == null || block.requirements == null) return;
        for(int i = 0; i < block.requirements.length; i++){
            if(block.requirements[i].item == from){
                block.requirements[i] = new ItemStack(to, block.requirements[i].amount);
            }
        }
    }
}
