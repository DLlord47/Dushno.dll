package dushno.content;

import arc.graphics.Color;
import mindustry.content.*;
import mindustry.gen.Sounds;
import mindustry.type.*;
import mindustry.world.blocks.power.ConsumeGenerator;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.consumers.ConsumeItemFlammable;
import mindustry.world.draw.*;
import mindustry.world.meta.BuildVisibility;

import dushno.world.blocks.power.FusionReactor;
import dushno.world.blocks.power.PlasmaReactor;
import dushno.world.blocks.power.SteamOutputGenerator;
import dushno.world.draw.DrawAnimatedFrames;

/** Power and gas-processing blocks: old-mod steam turbine, deuterium extractor, tritium breeder, plasma reactor and the D-T fusion reactor. */
public class DushnoPower{
    public static ConsumeGenerator steamTurbine;
    public static GenericCrafter deuteriumExtractor, tritiumBreeder;
    public static PlasmaReactor plasmaReactor;
    public static FusionReactor fusionReactor;

    public static void load(){
        steamTurbine = new ConsumeGenerator("steam-turbine"){{
            requirements(Category.power, BuildVisibility.shown, ItemStack.with(Items.copper, 80, Items.lead, 95, Items.graphite, 30, Items.silicon, 25, Items.metaglass, 40));
            shownPlanets.add(Planets.serpulo);
            consume(new ConsumeItemFlammable(0.75f));
            consumeLiquid(Liquids.water, 15f / 60f);

            hasLiquids = hasItems = hasPower = true;
            explodeOnFull = false;

            health = 925;
            size = 3;
            powerProduction = 11.5f;
            itemDuration = 120;
            itemCapacity = 20;
            outputLiquid = new LiquidStack(DushnoLiquids.steam, 5f / 60f);

            ambientSoundVolume = 0.06f;
            ambientSound = Sounds.loopSteam;
            generateEffect = Fx.generatespark;
            drawer = new DrawMulti(
                new DrawDefault(),
                new DrawAnimatedFrames("-turbine", 1, 1f, Color.white){{
                    additive = false;
                    spin = true;
                    rotateSpeed = 2f;
                    alwaysActive = true;
                    efficiencySpin = true;
                }},
                new DrawLiquidRegion(Liquids.water)
            );
        }};

        // Plasma reactor: extremely efficient (400 power + 6 plasma/s for two turbines), extremely dangerous:
        // needs coolant, and if its small plasma buffer cannot be drained it explodes catastrophically.
        plasmaReactor = new PlasmaReactor("plasma-reactor"){{
            requirements(Category.power, BuildVisibility.shown, ItemStack.with(Items.surgeAlloy, 500, Items.graphite, 1000, Items.silicon, 550, Items.lead, 900, DushnoItems.uranium235, 540, Items.phaseFabric, 230));
            shownPlanets.add(Planets.serpulo);
            size = 5;
            health = 1500;
            armor = 3f;
            powerProduction = 400f;
            plasmaOutput = DushnoLiquids.plasma;
            plasmaOutputRate = 6f / 60f;
            plasmaBufferCap = 24f;
            ambientSound = Sounds.loopFlux;
            ambientSoundVolume = 0.15f;
            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                new DrawDefault(),
                new DrawAnimatedFrames("-cover", 1, 1f, Color.white){{
                    additive = false;
                    alpha = 1f;
                }},
                new DrawAnimatedFrames("-glow", 1, 1f, Color.valueOf("d6f7ff")){{
                    additive = true;
                    alpha = 0.9f;
                }}
            );
        }};

        // Electrolysis of water: water -> deuterium (+ small oxygen loss), pink gas.
        deuteriumExtractor = new GenericCrafter("deuterium-extractor"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.lead, 120, Items.graphite, 90, Items.silicon, 120, Items.titanium, 70, Items.metaglass, 50));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            health = 260;
            craftTime = 60f;
            hasLiquids = hasPower = true;
            liquidCapacity = 60f;
            consumeLiquid(Liquids.water, 15f / 60f);
            consumePower(2.5f);
            outputLiquid = new LiquidStack(DushnoLiquids.deuterium, 6f / 60f);
            craftEffect = Fx.steam;
            drawer = new DrawMulti(
                new DrawDefault(),
                new DrawAnimatedFrames("-vents", 1, 1f, Color.white){{
                    additive = false;
                    alpha = 0.9f;
                }},
                new DrawWarmupRegion(){{
                    color = Color.white;
                }}
            );
        }};

        // Neutron irradiation of lithium: lithium + uranium-235 -> tritium, green gas.
        tritiumBreeder = new GenericCrafter("tritium-breeder"){{
            requirements(Category.crafting, BuildVisibility.shown, ItemStack.with(Items.copper, 200, Items.lead, 150, Items.silicon, 160, Items.titanium, 110, Items.thorium, 90, Items.metaglass, 60));
            shownPlanets.add(Planets.serpulo);
            size = 3;
            health = 280;
            craftTime = 120f;
            itemCapacity = 20;
            hasItems = hasPower = hasLiquids = true;
            liquidCapacity = 60f;
            consumeItems(ItemStack.with(DushnoItems.lithium, 2, DushnoItems.uranium235, 1));
            consumePower(4f);
            outputLiquid = new LiquidStack(DushnoLiquids.tritium, 3f / 60f);
            craftEffect = Fx.formsmoke;
        }};

        // D-T fusion reactor: deuterium + tritium -> power + helium (He-4 ash) + steam to neighbours.
        // Coolant (water / oxygen / cryofluid / helium) is handled by FusionReactor's thermal model:
        // without enough coolant the reactor melts down (weak explosion, strong radioactive wreck).
        fusionReactor = new FusionReactor("fusion-reactor"){{
            requirements(Category.power, BuildVisibility.shown, ItemStack.with(Items.surgeAlloy, 600, DushnoItems.superconductor, 120, DushnoItems.advancedConductor, 150, Items.plastanium, 450, Items.phaseFabric, 300, Items.silicon, 650, Items.titanium, 550, Items.lead, 800));
            shownPlanets.add(Planets.serpulo);
            size = 8;
            health = 3600;
            armor = 8f;
            hasLiquids = hasPower = true;
            hasItems = false;
            liquidCapacity = 40f;
            deuteriumRate = 6f / 60f;
            tritiumRate = 4f / 60f;
            powerProduction = 700f;
            // impact-reactor style spin-up: power/outputs scale with warmup^5
            warmupSpeed = 0.002f;
            warmupExponent = 5f;
            heliumOutput = DushnoLiquids.heliumGas;
            heliumOutputRate = 1f / 60f;
            steam = DushnoLiquids.steam;
            steamOutput = 15f / 60f;
            ambientSound = Sounds.loopFlux;
            ambientSoundVolume = 0.2f;
            generateEffect = Fx.generatespark;
            drawer = new DrawMulti(
                new DrawRegion("-bottom"),
                // Vanilla impact-reactor style: 4 plasma layers drawn simultaneously, each rotating
                // at its own speed (12, 18, 24, 30 deg/tick * totalProgress) with pulsing alpha.
                new DrawPlasma(){{
                    plasma1 = Color.valueOf("c8ffd8");
                    plasma2 = Color.valueOf("6fdc9f");
                }},
                new DrawDefault(),
                new DrawRegion("-armor")
            );
        }};
    }
}
