package dushno.content;

import arc.graphics.Color;
import mindustry.content.*;
import mindustry.gen.Sounds;
import mindustry.type.*;
import mindustry.world.Block;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.blocks.environment.OreBlock;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.draw.*;
import mindustry.world.meta.BuildVisibility;

import dushno.world.blocks.RadioactiveWreck;
import dushno.world.draw.DrawAnimatedFrames;
import dushno.world.blocks.distribution.AdaptItemBridge;
import dushno.world.blocks.distribution.StackBridge;
import dushno.world.blocks.production.MultiCrafter;

/**
 * Stage 1 blocks: ore blocks and minimal production chains for the new resources.
 * Everything here is sandbox-only and has no research tree integration yet.
 */
public class DushnoBlocks{
    public static OreBlock oreUranium, oreWolframite, oreQuartz;

    public static GenericCrafter aluminiumSmelter, aluminiumAlloySmelter, lithiumSeparator,
        uraniumEnricher, plutoniumBreeder, carbonLoom, conductorPress,
        superconductorFabricator, oxygenLiquefier, heliumExtractor, heliumSeparator, quartzSeparator;

    /** Composite factories (stage 4+): switch recipes via the config menu. */
    public static MultiCrafter compositePress, thermopress, radiationPress;

    public static StackBridge stackBridge;
    public static AdaptItemBridge adaptBridge;

    /** Lead walls: block radiation behind them. Radolite walls are much stronger shields. */
    public static Wall leadWall, largeLeadWall, radoliteWall, largeRadoliteWall;
    /** Debris left by a destroyed radioactive / thorium reactor (strong decaying radiation source). */
    public static Block radioactiveWreck;

    public static void load(){
        loadOres();
        loadProduction();
        loadDistribution();
    }

    private static void loadOres(){
        // Ore blocks are hidden from build menus and are not added to world generation yet.
        oreUranium = new OreBlock("ore-uranium", DushnoItems.uranium238);
        oreWolframite = new OreBlock("ore-wolframite", Items.tungsten);
        // Quartz ore from Vanilla Expansion (regular floor ore, 3 variants; no wall ores).
        oreQuartz = new OreBlock("ore-quartz", DushnoItems.quartz);
    }

    private static void loadProduction(){
        aluminiumSmelter = new GenericCrafter("aluminium-smelter"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 60, Items.lead, 50, Items.graphite, 30));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 60f;
            itemCapacity = 20;
            hasItems = hasPower = true;

            consumeItems(ItemStack.with(Items.scrap, 2));
            consumePower(1.5f);
            outputItem = new ItemStack(DushnoItems.aluminium, 1);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawDefault(), new DrawFlame(Color.valueOf("ffef99")));
        }};

        aluminiumAlloySmelter = new GenericCrafter("aluminium-alloy-smelter"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 80, Items.lead, 60, DushnoItems.aluminium, 40, Items.silicon, 30));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 90f;
            itemCapacity = 20;
            hasItems = hasPower = true;

            consumeItems(ItemStack.with(DushnoItems.aluminium, 2, Items.copper, 1));
            consumePower(2.5f);
            outputItem = new ItemStack(DushnoItems.aluminiumAlloy, 1);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-rotator", 1, 1f, Color.white){{
                additive = false;
                spin = true;
                rotateSpeed = 0.75f;
                alwaysActive = true;
                efficiencySpin = true;
            }});
        }};

        lithiumSeparator = new GenericCrafter("lithium-separator"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 100, Items.lead, 80, Items.silicon, 40, Items.metaglass, 50));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 90f;
            itemCapacity = 15;
            liquidCapacity = 40f;
            hasItems = hasLiquids = hasPower = true;

            consumeLiquid(Liquids.slag, 6f / 60f);
            consumeLiquid(Liquids.water, 12f / 60f);
            consumePower(2f);
            outputItem = new ItemStack(DushnoItems.lithium, 1);
            craftEffect = Fx.pulverizeMedium;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-top", 1, 1f, Color.white){{
                additive = false;
            }});
        }};

        uraniumEnricher = new GenericCrafter("uranium-enricher"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 150, Items.lead, 120, Items.titanium, 100, Items.silicon, 80, Items.plastanium, 60, Items.tungsten, 40));
            shownPlanets.add(Planets.serpulo);
            size = 2;
            craftTime = 120f;
            itemCapacity = 20;
            hasItems = hasPower = true;

            consumeItems(ItemStack.with(DushnoItems.uranium238, 3));
            consumePower(3.5f);
            outputItem = new ItemStack(DushnoItems.uranium235, 1);
            craftEffect = Fx.pulverizeMedium;
        }};

        plutoniumBreeder = new GenericCrafter("plutonium-breeder"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 180, Items.lead, 150, Items.titanium, 120, Items.silicon, 100, Items.tungsten, 60, DushnoItems.uranium238, 100));
            shownPlanets.add(Planets.serpulo);
            size = 2;
            craftTime = 180f;
            itemCapacity = 20;
            hasItems = hasPower = true;

            consumeItems(ItemStack.with(DushnoItems.uranium238, 5));
            consumePower(6f);
            outputItem = new ItemStack(DushnoItems.plutonium, 1);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-top", 1, 1f, Color.white){{
                additive = true;
                alpha = 0.85f;
            }});
        }};

        carbonLoom = new GenericCrafter("carbon-loom"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 120, Items.lead, 100, Items.titanium, 80, Items.plastanium, 60, Items.graphite, 50));
            shownPlanets.add(Planets.serpulo);
            size = 4;
            craftTime = 90f;
            itemCapacity = 20;
            hasItems = hasPower = true;

            consumeItems(ItemStack.with(Items.plastanium, 2, Items.graphite, 2));
            consumePower(3f);
            outputItem = new ItemStack(DushnoItems.carbonFiber, 1);
            craftEffect = Fx.formsmoke;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-rotator", 1, 1f, Color.white){{
                additive = false;
                spin = true;
                rotateSpeed = 0.75f;
                alwaysActive = true;
                efficiencySpin = true;
            }});
        }};

        conductorPress = new GenericCrafter("conductor-press"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 120, Items.lead, 100, Items.titanium, 80, Items.silicon, 60, Items.plastanium, 40));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 60f;
            itemCapacity = 20;
            hasItems = hasPower = true;

            consumeItems(ItemStack.with(Items.titanium, 2, Items.silicon, 2, DushnoItems.gold, 1));
            consumePower(2.5f);
            outputItem = new ItemStack(DushnoItems.advancedConductor, 1);
            craftEffect = Fx.pulverizeMedium;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-rotator", 1, 1f, Color.white){{
                additive = false;
                spin = true;
                rotateSpeed = 0.75f;
                alwaysActive = true;
                efficiencySpin = true;
            }});
        }};

        superconductorFabricator = new GenericCrafter("superconductor-fabricator"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 150, Items.lead, 120, Items.titanium, 100, Items.silicon, 80, Items.plastanium, 60, Items.graphite, 60));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 120f;
            itemCapacity = 20;
            liquidCapacity = 30f;
            hasItems = hasLiquids = hasPower = true;

            consumeItems(ItemStack.with(DushnoItems.advancedConductor, 2));
            consumeLiquid(DushnoLiquids.helium, 3f / 60f);
            consumePower(5f);
            outputItem = new ItemStack(DushnoItems.superconductor, 1);
            craftEffect = Fx.formsmoke;
            drawer = new DrawMulti(new DrawDefault(), new DrawWarmupRegion(){{ color = Color.white; }});
        }};

        oxygenLiquefier = new GenericCrafter("oxygen-liquefier"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 80, Items.lead, 60, Items.silicon, 40, Items.metaglass, 30));
            shownPlanets.add(Planets.serpulo);
            size = 2;
            craftTime = 60f;
            liquidCapacity = 40f;
            hasItems = false;
            hasLiquids = hasPower = true;

            consumeLiquid(Liquids.water, 12f / 60f);
            consumePower(1.5f);
            outputLiquid = new LiquidStack(DushnoLiquids.oxygen, 6f / 60f);
            craftEffect = Fx.steam;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-top", 1, 1f, Color.white){{
                additive = false;
            }});
        }};

        // Early, weak source of gaseous helium: trace extraction from water.
        heliumExtractor = new GenericCrafter("helium-extractor"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 100, Items.lead, 80, Items.silicon, 50, Items.metaglass, 40));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 60f;
            liquidCapacity = 50f;
            hasItems = false;
            hasLiquids = hasPower = true;

            consumeLiquid(Liquids.water, 30f / 60f);
            consumePower(2.5f);
            outputLiquid = new LiquidStack(DushnoLiquids.heliumGas, 1f / 60f);
            craftEffect = Fx.steam;
            ambientSound = Sounds.loopSteam;
            ambientSoundVolume = 0.04f;
            drawer = new DrawMulti(new DrawDefault(), new DrawWarmupRegion(){{ color = Color.white; }});
        }};

        // Liquefaction of gaseous helium with cryofluid: He(gas) + cryofluid -> liquid helium.
        heliumSeparator = new GenericCrafter("helium-separator"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 120, Items.lead, 100, Items.titanium, 80, Items.silicon, 60, Items.plastanium, 40));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 60f;
            liquidCapacity = 60f;
            hasItems = false;
            hasLiquids = hasPower = true;

            consumeLiquid(DushnoLiquids.heliumGas, 4f / 60f);
            consumeLiquid(Liquids.cryofluid, 6f / 60f);
            consumePower(2.5f);
            outputLiquid = new LiquidStack(DushnoLiquids.helium, 4f / 60f);
            craftEffect = Fx.steam;
            drawer = new DrawMulti(new DrawDefault(), new DrawWarmupRegion(){{ color = Color.white; }});
        }};

        quartzSeparator = new GenericCrafter("quartz-separator"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 50, Items.lead, 40));
            shownPlanets.add(Planets.serpulo);
            size = 1;
            craftTime = 40f;
            itemCapacity = 10;
            hasItems = true;
            hasPower = false;

            consumeItems(ItemStack.with(Items.sand, 10));
            outputItem = new ItemStack(DushnoItems.quartz, 1);
            craftEffect = Fx.pulverizeSmall;
            updateEffect = Fx.pulverizeSmall;
            updateEffectChance = 0.05f;
            ambientSound = Sounds.loopGrind;
            ambientSoundVolume = 0.03f;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-rotator", 1, 1f, Color.white){{
                additive = false;
                spin = true;
                rotateSpeed = 1.5f;
                alwaysActive = true;
                efficiencySpin = true;
            }}, new DrawRegion("-top"));
        }};

        // Composite press (stage 4): conductive plate + reinforced glass.
        compositePress = new MultiCrafter("composite-press"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 100, Items.lead, 80, Items.silicon, 60, Items.metaglass, 50));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            itemCapacity = 30;
            hasItems = hasPower = true;
            consumePower(3f);

            craftEffect = Fx.pulverizeMedium;
            ambientSound = Sounds.loopElectricHum;
            ambientSoundVolume = 0.05f;
            drawer = new DrawMulti(new DrawDefault(), new DrawAnimatedFrames("-rotator", 1, 1f, Color.white){{
                additive = false;
                spin = true;
                rotateSpeed = 1.2f;
                alwaysActive = true;
                efficiencySpin = true;
            }});

            // Conductive plate: plastanium base with gold contact strips.
            addRecipe(
                ItemStack.with(Items.plastanium, 2, DushnoItems.gold, 1),
                ItemStack.with(DushnoItems.conductivePlate, 1),
                60f
            );
            // Reinforced glass: quartz pressed into metaglass.
            addRecipe(
                ItemStack.with(DushnoItems.quartz, 2, Items.metaglass, 2),
                ItemStack.with(DushnoItems.reinforcedGlass, 2),
                60f
            );
            configurable = recipes.size > 1;
        }};

        // Thermopress (stage 5): thermoshield + conductive panel.
        thermopress = new MultiCrafter("thermopress"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 180, Items.lead, 150, Items.titanium, 120, Items.plastanium, 100, DushnoItems.carbonFiber, 40, Items.tungsten, 60));
            shownPlanets.add(Planets.serpulo);
            size = 4;
            itemCapacity = 40;
            hasItems = hasPower = true;
            consumePower(5f);

            craftEffect = Fx.smeltsmoke;
            ambientSound = Sounds.loopSmelter;
            ambientSoundVolume = 0.06f;
            drawer = new DrawMulti(new DrawDefault(), new DrawFlame(Color.valueOf("ffb066")){{
                flameRadius = 4f;
                flameRadiusIn = 2.2f;
            }});

            // Thermoshield: tungsten frame with carbon fiber and graphite.
            addRecipe(
                ItemStack.with(Items.tungsten, 2, DushnoItems.carbonFiber, 1, Items.graphite, 2),
                ItemStack.with(DushnoItems.thermoshield, 1),
                90f
            );
            // Conductive panel: carbon fiber + advanced conductor + gold.
            addRecipe(
                ItemStack.with(DushnoItems.carbonFiber, 2, DushnoItems.advancedConductor, 2, DushnoItems.gold, 1),
                ItemStack.with(DushnoItems.conductivePanel, 1),
                90f
            );
            configurable = recipes.size > 1;
        }};

        // Radiation press (stage 6): radolite.
        radiationPress = new MultiCrafter("radiation-press"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 150, Items.lead, 120, Items.titanium, 100, Items.plastanium, 80, Items.metaglass, 60));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            itemCapacity = 30;
            hasItems = hasPower = true;
            consumePower(7f);

            craftEffect = Fx.smeltsmoke;
            ambientSound = Sounds.loopSmelter;
            ambientSoundVolume = 0.06f;
            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawArcSmelt(){{
                    flameColor = Color.valueOf("8fe6a0");
                    midColor = Color.valueOf("d8ffe0");
                }},
                new DrawDefault()
            );

            // Radolite: lead + plastanium + reinforced glass.
            addRecipe(
                ItemStack.with(Items.lead, 4, Items.plastanium, 2, DushnoItems.reinforcedGlass, 2),
                ItemStack.with(DushnoItems.radolite, 1),
                120f
            );
            configurable = recipes.size > 1;
        }};

        leadWall = new Wall("lead-wall"){{
            requirements(Category.defense, BuildVisibility.shown, ItemStack.with(Items.lead, 6));
            shownPlanets.add(Planets.serpulo);
            size = 1;
            health = 320;
            armor = 4f;
        }};

        largeLeadWall = new Wall("large-lead-wall"){{
            requirements(Category.defense, BuildVisibility.shown, ItemStack.with(Items.lead, 24));
            shownPlanets.add(Planets.serpulo);
            size = 2;
            health = 1280;
            armor = 6f;
        }};

        radoliteWall = new Wall("radolite-wall"){{
            requirements(Category.defense, BuildVisibility.shown, ItemStack.with(DushnoItems.radolite, 4));
            shownPlanets.add(Planets.serpulo);
            size = 1;
            health = 480;
            armor = 6f;
        }};

        largeRadoliteWall = new Wall("large-radolite-wall"){{
            requirements(Category.defense, BuildVisibility.shown, ItemStack.with(DushnoItems.radolite, 16));
            shownPlanets.add(Planets.serpulo);
            size = 2;
            health = 1920;
            armor = 8f;
        }};

        radioactiveWreck = new RadioactiveWreck("radioactive-wreck"){{
            shownPlanets.add(Planets.serpulo);
        }};
    }

    private static void loadDistribution(){
        // New Horizon link logic: links in any direction within range, up to 3 incoming links.
        adaptBridge = new AdaptItemBridge("adapt-bridge"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.copper, 50, Items.lead, 40));
            shownPlanets.add(Planets.serpulo);
            size = 1;
        }};

        // Old mod StackBridge class: stack transport and dumping.
        stackBridge = new StackBridge("stack-bridge"){{
            requirements(Category.distribution, BuildVisibility.shown, ItemStack.with(Items.copper, 60, Items.lead, 50, Items.graphite, 30));
            shownPlanets.add(Planets.serpulo);
            size = 1;
            range = 6;
        }};
    }
}
