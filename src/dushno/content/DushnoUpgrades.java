package dushno.content;

import arc.graphics.Color;
import mindustry.content.*;
import mindustry.gen.Sounds;
import mindustry.type.*;
import mindustry.world.blocks.production.AttributeCrafter;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.draw.*;
import mindustry.world.meta.Attribute;
import mindustry.world.meta.BuildVisibility;

/**
 * Stage 2: improved versions of vanilla Serpulo factories, ported from the old mod.
 * Requirements are intentionally empty for now (sandbox testing); the recipes are adapted
 * to the new resource tree (no mod-only liquids such as steam).
 */
public class DushnoUpgrades{
    public static GenericCrafter graphiteCompressor, siliconFabricator, metaglassFabricator,
        oilCrystallizer, scrapper, pyratiteCentrifuge, blastCentrifuge, cryofluidStirrer, cryofluidPlant;
    public static AttributeCrafter plastaniumCondenser;

    public static void load(){
        // Replaces the vanilla Multi Press: 4 graphite per 45 ticks.
        graphiteCompressor = new GenericCrafter("graphite-compressor"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 60, Items.lead, 50));
            shownPlanets.add(Planets.serpulo);
            size = 4;
            craftTime = 45f;
            itemCapacity = 30;
            liquidCapacity = 100f;
            hasItems = hasLiquids = hasPower = true;

            consumeItems(ItemStack.with(Items.coal, 5));
            consumeLiquid(Liquids.water, 0.2f);
            consumePower(3f);
            outputItem = new ItemStack(Items.graphite, 4);
            craftEffect = Fx.steam;
        }};

        // Replaces the vanilla Silicon Smelter: 16 silicon per craft, scales with heat.
        siliconFabricator = new GenericCrafter("silicon-fabricator"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 80, Items.lead, 60, Items.graphite, 40, Items.metaglass, 30));
            shownPlanets.add(Planets.serpulo);
            size = 4;
            craftTime = 90f;
            itemCapacity = 60;
            hasItems = hasPower = true;
            hasLiquids = false;

            consumeItems(ItemStack.with(Items.graphite, 4, Items.sand, 16, Items.lead, 4));
            consumePower(4.45f);
            outputItem = new ItemStack(Items.silicon, 16);
            craftEffect = Fx.smeltsmoke;
            ambientSound = Sounds.loopSmelter;
            drawer = new DrawMulti(new DrawDefault(), new DrawFlame(Color.valueOf("ffef99")));
        }};

        // Replaces the vanilla Kiln: 8 metaglass per craft.
        metaglassFabricator = new GenericCrafter("metaglass-fabricator"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 60, Items.lead, 50, Items.graphite, 30));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 60f;
            itemCapacity = 40;
            hasItems = hasPower = true;
            hasLiquids = false;

            consumeItems(ItemStack.with(Items.lead, 3, Items.sand, 3, Items.graphite, 2));
            consumePower(1.4f);
            outputItem = new ItemStack(Items.metaglass, 8);
            ambientSoundVolume = 0.07f;
            ambientSound = Sounds.loopSmelter;
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawDefault(), new DrawFlame(Color.valueOf("ffef99")));
        }};

        // Replaces the vanilla Plastanium Compressor: 3 plastanium per craft, boosted by oil tiles.
        plastaniumCondenser = new AttributeCrafter("plastanium-condenser"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 120, Items.lead, 100, Items.titanium, 80, Items.silicon, 50, Items.metaglass, 40));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            health = 530;
            craftTime = 60f;
            itemCapacity = 20;
            liquidCapacity = 180f;
            hasItems = hasPower = hasLiquids = true;

            attribute = Attribute.oil;
            consumeItem(Items.titanium, 4);
            consumeLiquid(Liquids.oil, 0.6f);
            consumePower(4.5f);
            outputItem = new ItemStack(Items.plastanium, 3);
            craftEffect = Fx.formsmoke;
            updateEffect = Fx.plasticburn;
            drawer = new DrawMulti(new DrawDefault(), new DrawFade());
        }};

        // Replaces the vanilla Cryofluid Mixer (small version): 30 cryofluid/s.
        cryofluidStirrer = new GenericCrafter("cryofluid-stirrer"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 100, Items.lead, 80, Items.titanium, 60, Items.silicon, 50));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 90f;
            liquidCapacity = 120f;
            hasPower = hasItems = hasLiquids = solid = outputsLiquid = true;
            rotate = false;

            consumeItem(Items.titanium, 1);
            consumeLiquid(Liquids.water, 0.5f);
            consumePower(2f);
            outputLiquid = new LiquidStack(Liquids.cryofluid, 0.5f);
            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawLiquidTile(Liquids.water),
                new DrawLiquidTile(Liquids.cryofluid){{ drawLiquidLight = true; }},
                new DrawDefault(),
                new DrawRegion("-top")
            );
        }};

        // Replaces the vanilla Cryofluid Mixer (large version): 60 cryofluid/s.
        cryofluidPlant = new GenericCrafter("cryofluid-plant"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 120, Items.lead, 100, Items.titanium, 80, Items.silicon, 50));
            shownPlanets.add(Planets.serpulo);
            size = 4;
            craftTime = 90f;
            liquidCapacity = 120f;
            hasPower = hasItems = hasLiquids = solid = outputsLiquid = true;
            rotate = false;

            consumeItem(Items.titanium, 3);
            consumeLiquid(Liquids.water, 1f);
            consumePower(3.5f);
            outputLiquid = new LiquidStack(Liquids.cryofluid, 1f);
            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawLiquidTile(Liquids.water),
                new DrawLiquidTile(Liquids.cryofluid){{ drawLiquidLight = true; }},
                new DrawDefault(),
                new DrawRegion("-top")
            );
        }};

        // Replaces the vanilla Coal Centrifuge: 3 coal per 30 ticks.
        oilCrystallizer = new GenericCrafter("oil-crystallizer"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 100, Items.lead, 80, Items.graphite, 50, Items.titanium, 40, Items.silicon, 30));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 30f;
            hasPower = hasItems = hasLiquids = true;
            rotateDraw = false;

            consumeLiquid(Liquids.oil, 0.6f);
            consumePower(1.1f);
            outputItem = new ItemStack(Items.coal, 3);
            craftEffect = Fx.coalSmeltsmoke;
        }};

        // Replaces the vanilla Disassembler (scrap source for the aluminium chain).
        scrapper = new GenericCrafter("scrapper"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 40, Items.lead, 30));
            shownPlanets.add(Planets.serpulo);
            size = 2;
            craftTime = 30f;
            itemCapacity = 15;
            hasItems = true;

            consumeItems(ItemStack.with(Items.copper, 2, Items.sand, 3));
            consumePower(0.75f);
            outputItem = new ItemStack(Items.scrap, 1);
            ambientSoundVolume = 0.025f;
            craftEffect = Fx.pulverizeMedium;
            ambientSound = Sounds.loopGrind;
            drawer = new DrawMulti(
                new DrawDefault(),
                new DrawRegion("-rotator", 2.25f, true),
                new DrawRegion("-top")
            );
        }};

        // Replaces the vanilla Pyratite Mixer: 4 pyratite per craft, slag-heated.
        pyratiteCentrifuge = new GenericCrafter("pyratite-centrifuge"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 70, Items.lead, 60, Items.graphite, 30));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 60f;
            itemCapacity = 20;
            liquidCapacity = 40f;
            hasPower = hasItems = hasLiquids = true;

            consumeItems(ItemStack.with(Items.coal, 3, Items.lead, 6, Items.sand, 6));
            consumeLiquid(Liquids.slag, 0.2f);
            consumePower(2f);
            outputItem = new ItemStack(Items.pyratite, 4);
            ambientSound = Sounds.loopMachineSpin;
        }};

        // Replaces the vanilla Blast Mixer: 6 blast compound per craft.
        blastCentrifuge = new GenericCrafter("blast-centrifuge"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 100, Items.lead, 80, Items.graphite, 40, Items.titanium, 30, Items.metaglass, 20));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            craftTime = 90f;
            itemCapacity = 20;
            liquidCapacity = 40f;
            hasPower = hasItems = hasLiquids = true;

            consumeItems(ItemStack.with(Items.pyratite, 6, Items.sporePod, 6));
            consumeLiquid(Liquids.oil, 0.3f);
            consumePower(3f);
            outputItem = new ItemStack(Items.blastCompound, 6);
            ambientSound = Sounds.loopMachineSpin;
        }};
    }
}
