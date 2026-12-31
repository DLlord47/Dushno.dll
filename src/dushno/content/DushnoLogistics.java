package dushno.content;

import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.liquid.*;
import mindustry.world.blocks.storage.Unloader;
import mindustry.world.meta.BuildVisibility;

import dushno.world.blocks.distribution.CustomItemBridge;
import dushno.world.blocks.distribution.StackBridge;

/** Java logistics blocks ported from the old mod; starium / starium-alloy recipes became uranium ones. */
public class DushnoLogistics{
    public static Unloader microUnloader, layeredUnloader;
    public static StackConveyor compositeStackConveyor, conductiveRailStack, singularityStackConveyor;
    public static StackBridge plastaniumBridge, uraniumBridge, surgeRailBridge;
    public static BufferedItemBridge titaniumBridge;
    public static CustomItemBridge tungstenBridge;
    public static LiquidBridge titaniumBridgeConduit, uraniumBridgeConduit;
    public static Conduit uraniumConduit;

    public static void load(){
        // distribution
        microUnloader = new Unloader("micro-unloader"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.copper, 22, Items.lead, 5, Items.graphite, 5));
            shownPlanets.add(Planets.serpulo);
            speed = 15f;
        }};

        // Stack conveyors: two conductive-composite tiers + one placeholder endgame tier
        // (dedicated endgame material is not added yet; existing endgame materials are used as a placeholder).
        compositeStackConveyor = new StackConveyor("composite-stack-conveyor"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.silicon, 2, DushnoItems.conductivePlate, 2, DushnoItems.reinforcedGlass, 1));
            shownPlanets.add(Planets.serpulo);
            speed = 5f / 60f;
            itemCapacity = 20;
            health = 105;
        }};
        conductiveRailStack = new StackConveyor("conductive-rail-stack"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.silicon, 4, DushnoItems.conductivePanel, 2, DushnoItems.carbonFiber, 2, DushnoItems.thermoshield, 1));
            shownPlanets.add(Planets.serpulo);
            speed = 6f / 60f;
            itemCapacity = 30;
            health = 200;
        }};
        singularityStackConveyor = new StackConveyor("singularity-stack-conveyor"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.silicon, 6, DushnoItems.superconductor, 3, Items.tungsten, 2, DushnoItems.radolite, 1));
            shownPlanets.add(Planets.serpulo);
            outputRouter = false;
            health = 260;
            speed = 6f / 60f;
            itemCapacity = 50;
        }};
        plastaniumBridge = new StackBridge("plastanium-bridge"){{
            range = 5;
            displayedSpeed = 40f;
            maxStackSize = 10;
            transportDelay = 10;
            itemCapacity = 20;
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.graphite, 6, Items.silicon, 6, Items.plastanium, 6, Items.metaglass, 4));
            shownPlanets.add(Planets.serpulo);
        }};
        uraniumBridge = new StackBridge("uranium-bridge"){{
            range = 7;
            displayedSpeed = 100f;
            maxStackSize = 20;
            transportDelay = 5;
            itemCapacity = 40;
            health = 105;
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.silicon, 12, Items.plastanium, 6, DushnoItems.uranium238, 8));
            shownPlanets.add(Planets.serpulo);
        }};
        surgeRailBridge = new StackBridge("surge-rail-bridge"){{
            range = 7;
            displayedSpeed = 400f;
            maxStackSize = 40;
            transportDelay = 5;
            itemCapacity = 80;
            health = 200;
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.silicon, 12, Items.plastanium, 6, Items.surgeAlloy, 6, Items.metaglass, 4));
            shownPlanets.add(Planets.serpulo);
        }};
        titaniumBridge = new BufferedItemBridge("titanium-bridge"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.copper, 6, Items.lead, 6, Items.titanium, 4));
            shownPlanets.add(Planets.serpulo);
            fadeIn = moveArrows = true;
            range = 5;
            bufferCapacity = 22;
            arrowSpacing = 6f;
        }};
        tungstenBridge = new CustomItemBridge("tungsten-bridge"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.silicon, 8, Items.lead, 8, Items.tungsten, 4));
            shownPlanets.add(Planets.serpulo);
            fadeIn = moveArrows = true;
            range = 7;
            bufferCapacity = 20;
            speed = 2.5f;
            displayedSpeed = 22f;
            arrowSpacing = 6f;
        }};
        layeredUnloader = new Unloader("layered-unloader"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.titanium, 50, Items.silicon, 60, Items.graphite, 10));
            shownPlanets.add(Planets.serpulo);
            speed = 3f;
        }};

        // liquid
        titaniumBridgeConduit = new LiquidBridge("titanium-bridge-conduit"){{
            requirements(Category.liquid, BuildVisibility.shown, ItemStack.with(Items.metaglass, 6, Items.graphite, 4, Items.titanium, 2));
            shownPlanets.add(Planets.serpulo);
            fadeIn = moveArrows = hasPower = false;
            health = 90;
            range = 7;
            arrowSpacing = 6f;
        }};
        uraniumConduit = new Conduit("uranium-conduit"){{
            requirements(Category.liquid, BuildVisibility.shown, ItemStack.with(Items.metaglass, 3, DushnoItems.uranium238, 1));
            shownPlanets.add(Planets.serpulo);
            liquidCapacity = 24f;
            liquidPressure = 1.6f;
            health = 105;
        }};
        uraniumBridgeConduit = new LiquidBridge("uranium-bridge-conduit"){{
            requirements(Category.liquid, BuildVisibility.shown, ItemStack.with(Items.metaglass, 8, Items.graphite, 6, DushnoItems.uranium238, 4));
            shownPlanets.add(Planets.serpulo);
            fadeIn = moveArrows = hasPower = false;
            health = 105;
            range = 9;
            arrowSpacing = 6f;
        }};
    }
}
