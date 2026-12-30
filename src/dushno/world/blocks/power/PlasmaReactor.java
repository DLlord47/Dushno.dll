package dushno.world.blocks.power;

import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.gen.Building;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.logic.LAccess;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.blocks.power.PowerGenerator;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValue;

import dushno.content.DushnoItems;
import dushno.content.DushnoLiquids;

/**
 * Plasma reactor: extremely efficient, extremely dangerous.
 * <ul>
 *     <li>Burns 3 uranium-235 + 1 blast compound + 2 surge alloy per cycle and produces a lot of power
 *     (400) plus plasma (6/s) for plasma turbines.</li>
 *     <li>Needs coolant (water / oxygen / cryofluid / liquid helium). Heat uses the same model as the other
 *     reactors: cooling capacity comes from the coolant currently stored; if it is insufficient, heat grows
 *     by the deficit. At 100% heat the reactor melts down violently.</li>
 *     <li>Plasma is stored in a small buffer (24 units). If it is not drained fast enough to turbines/pipes,
 *     the buffer fills up and the reactor explodes.</li>
 *     <li>The explosion is catastrophic (large radius, huge damage, fires, plasma puddles) and leaves a
 *     very strong radioactive meltdown field.</li>
 * </ul>
 */
public class PlasmaReactor extends PowerGenerator{
    /** Ticks per fuel recipe cycle. */
    public float itemDuration = 360f;
    /** Heat fraction per second produced while burning. */
    public float baseHeatRate = 0.13f;
    public float passiveCooling = 0.01f;
    public float coolingRate = 0.25f;
    /** Heat fraction removed per liquid unit of water / oxygen / cryofluid / liquid helium. */
    public float waterCooling = 0.02f, oxygenCooling = 0.035f, cryoCooling = 0.05f, heliumCooling = 0.065f;
    /** Coolant buffer quotas (matches the nuclear reactor). */
    public float coolantPerLiquidCap = 8f, coolantTotalCap = 16f;
    /** Plasma output buffer quota: reaching it causes an explosion. */
    public float plasmaBufferCap = 24f;

    public int uraniumPerCraft = 3, blastPerCraft = 1, surgePerCraft = 2;
    public int uraniumCap = 12, blastCap = 4, surgeCap = 8;

    public Liquid plasmaOutput;
    /** Plasma produced per tick at full efficiency. */
    public float plasmaOutputRate = 6f / 60f;

    public float warmupSpeed = 0.04f;
    public float smokeThreshold = 0.3f;

    private static final Color coolantBarColor = Color.valueOf("83d6e8");
    private static final Color coolantUseColor = Color.valueOf("ff7a6e");

    public static final Stat recipeStat = new Stat("dushno-plasma-recipe");

    public PlasmaReactor(String name){
        super(name);
        hasItems = true;
        hasLiquids = true;
        hasPower = true;
        itemCapacity = 30;
        liquidCapacity = 40;
        emitLight = true;
        rebuildable = false;

        // Catastrophic explosion.
        explosionRadius = 24;
        explosionDamage = 12000;
        explosionMinWarmup = 0f;
        explosionShake = 10f;
        explosionShakeDuration = 24f;
        explosionBreaksProps = true;
        explosionFireballs = 8;
        explosionIgnitionChance = 0.6f;
        explosionScorchSize = 4;
        explodeEffect = Fx.massiveExplosion;
        explodeSound = Sounds.explosionReactor2;
        explosionPuddles = 12;
        explosionPuddleAmount = 200f;
    }

    @Override
    public void init(){
        if(explosionPuddleLiquid == null && plasmaOutput != null){
            explosionPuddleLiquid = plasmaOutput;
        }
        super.init();
    }

    @Override
    public void setStats(){
        stats.timePeriod = itemDuration;
        super.setStats();
        stats.add(Stat.productionTime, itemDuration / 60f, StatUnit.seconds);
        stats.add(recipeStat, (StatValue)cell -> cell.table(t -> {
            t.left();
            addItemRow(t, DushnoItems.uranium235, uraniumPerCraft);
            addItemRow(t, Items.blastCompound, blastPerCraft);
            addItemRow(t, Items.surgeAlloy, surgePerCraft);
        }).left());
        stats.add(ThermalReactor.coolantStat, (StatValue)cell -> cell.table(t -> {
            t.left();
            addCoolantRow(t, Liquids.water, waterCooling);
            addCoolantRow(t, DushnoLiquids.oxygen, oxygenCooling);
            addCoolantRow(t, Liquids.cryofluid, cryoCooling);
            addCoolantRow(t, DushnoLiquids.helium, heliumCooling);
        }).left());
        stats.add(ThermalReactor.bufferStat, (StatValue)cell -> cell.table(t -> {
            t.left();
            addBufferRow(t, Liquids.water, coolantPerLiquidCap);
            addBufferRow(t, DushnoLiquids.oxygen, coolantPerLiquidCap);
            addBufferRow(t, Liquids.cryofluid, coolantPerLiquidCap);
            addBufferRow(t, DushnoLiquids.helium, coolantPerLiquidCap);
            t.add("[lightgray]" + Core.bundle.format("dushno-reactor-buffer-coolant-total", Strings.autoFixed(coolantTotalCap, 0)) + "[]").left().width(330f).wrap().row();
            if(plasmaOutput != null) addBufferRow(t, plasmaOutput, plasmaBufferCap);
            t.add("[lightgray]" + Core.bundle.format("dushno-reactor-buffer-total", Strings.autoFixed(liquidCapacity, 0)) + "[]").left().width(330f).wrap();
        }).left());
        if(plasmaOutput != null){
            stats.add(Stat.output, (StatValue)cell -> cell.table(t -> {
                t.left();
                t.image(plasmaOutput.uiIcon).size(20f).padRight(4f);
                t.add("[lightgray]" + plasmaOutput.localizedName + " " + Strings.autoFixed(plasmaOutputRate * 60f, 2) + " " + StatUnit.liquidUnits.localized() + StatUnit.perSecond.localized() + "[]").left();
            }).left());
        }
    }

    private void addItemRow(Table table, Item item, int amount){
        if(item == null) return;
        table.image(item.uiIcon).size(20f).padRight(4f);
        table.add(item.localizedName + " x" + amount).left().width(330f).wrap();
        table.row();
    }

    private void addCoolantRow(Table table, Liquid liquid, float power){
        if(liquid == null) return;
        table.image(liquid.uiIcon).size(20f).padRight(4f);
        table.add(liquid.localizedName + "  [lightgray]" + Core.bundle.format("stat.dushno-reactor-coolant-info", Strings.autoFixed(power, 3)) + "[]").left().width(330f).wrap();
        table.row();
    }

    private void addBufferRow(Table table, Liquid liquid, float cap){
        if(liquid == null) return;
        table.image(liquid.uiIcon).size(20f).padRight(4f);
        table.add(liquid.localizedName + "  [lightgray]" + Core.bundle.format("dushno-reactor-buffer-row", Strings.autoFixed(cap, 0)) + "[]").left().width(330f).wrap();
        table.row();
    }

    @Override
    public void setBars(){
        super.setBars();
        removeBar("liquid");
        addBar("heat", (PlasmaReactorBuild entity) -> new Bar("bar.heat", Pal.lightOrange, () -> entity.heat));
        addBar("coolant", (PlasmaReactorBuild entity) -> new Bar(
            () -> entity.activeCoolant != null ? entity.activeCoolant.localizedName : Core.bundle.get("stat.dushno-reactor-coolant"),
            () -> entity.activeCoolant != null ? entity.activeCoolant.color : coolantBarColor,
            () -> entity.activeCoolant == null ? 0f : Mathf.clamp(entity.liquids.get(entity.activeCoolant) / coolantPerLiquidCap)
        ));
        addBar("coolantUse", (PlasmaReactorBuild entity) -> new Bar(
            () -> Core.bundle.format("dushno-reactor-coolant-use", Strings.autoFixed(entity.coolantUseRate, 2)),
            () -> coolantUseColor,
            () -> Mathf.clamp(entity.coolantUseRate / 10f)
        ));
        if(plasmaOutput != null){
            addBar("plasma", (PlasmaReactorBuild entity) -> new Bar(
                () -> plasmaOutput.localizedName,
                () -> plasmaOutput.color,
                () -> Mathf.clamp(entity.liquids.get(plasmaOutput) / plasmaBufferCap)
            ));
        }
    }

    public class PlasmaReactorBuild extends GeneratorBuild{
        public float heat;
        public float burnProgress;
        public float warmup;
        public float totalProgress;
        public float coolantUseRate;
        public Liquid activeCoolant;

        @Override
        public float warmup(){
            return warmup;
        }

        @Override
        public float totalProgress(){
            return totalProgress;
        }

        @Override
        public boolean shouldExplode(){
            return super.shouldExplode() || heat >= 0.999f
                || (plasmaOutput != null && liquids.get(plasmaOutput) >= plasmaBufferCap - 0.02f);
        }

        @Override
        public int getMaximumAccepted(Item item){
            if(item == DushnoItems.uranium235) return uraniumCap;
            if(item == Items.blastCompound) return blastCap;
            if(item == Items.surgeAlloy) return surgeCap;
            return 0;
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            if(item == DushnoItems.uranium235) return items.get(item) < uraniumCap;
            if(item == Items.blastCompound) return items.get(item) < blastCap;
            if(item == Items.surgeAlloy) return items.get(item) < surgeCap;
            return false;
        }

        private boolean isCoolant(Liquid liquid){
            return liquid != null && (liquid == Liquids.water || liquid == Liquids.cryofluid
                || liquid == DushnoLiquids.oxygen || liquid == DushnoLiquids.helium);
        }

        private float totalCoolants(){
            return liquids.get(Liquids.water) + liquids.get(Liquids.cryofluid)
                + liquids.get(DushnoLiquids.oxygen) + liquids.get(DushnoLiquids.helium);
        }

        private float totalLiquids(){
            return totalCoolants() + (plasmaOutput != null ? liquids.get(plasmaOutput) : 0f);
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid){
            if(!isCoolant(liquid)) return false;
            return liquids.get(liquid) < coolantPerLiquidCap - 0.001f
                && totalCoolants() < coolantTotalCap - 0.001f
                && totalLiquids() < liquidCapacity - 0.001f;
        }

        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount){
            if(amount <= 0f || !isCoolant(liquid)) return;
            float room = Math.min(coolantPerLiquidCap - liquids.get(liquid),
                Math.min(coolantTotalCap - totalCoolants(), liquidCapacity - totalLiquids()));
            if(room > 0f){
                liquids.add(liquid, Math.min(amount, room));
            }
        }

        @Override
        public void updateTile(){
            float dt = delta() / 60f;

            // 1. Fuel recipe (whole items).
            boolean hasFuel = items.get(DushnoItems.uranium235) >= uraniumPerCraft
                && items.get(Items.blastCompound) >= blastPerCraft
                && items.get(Items.surgeAlloy) >= surgePerCraft;
            boolean burning = enabled && hasFuel;

            if(burning){
                burnProgress += delta() / itemDuration;
                if(burnProgress >= 1f){
                    burnProgress -= 1f;
                    items.remove(DushnoItems.uranium235, uraniumPerCraft);
                    items.remove(Items.blastCompound, blastPerCraft);
                    items.remove(Items.surgeAlloy, surgePerCraft);
                }
            }

            warmup = Mathf.approachDelta(warmup, burning ? 1f : 0f, warmupSpeed);
            totalProgress += warmup * Time.delta;
            productionEfficiency = burning ? 1f : 0f;

            // 2. Thermal model (same rule as the other reactors).
            float heatOut = burning ? baseHeatRate * dt : 0f;

            float heliumAvail = liquids.get(DushnoLiquids.helium);
            float cryoAvail = liquids.get(Liquids.cryofluid);
            float oxygenAvail = liquids.get(DushnoLiquids.oxygen);
            float waterAvail = liquids.get(Liquids.water);
            float coolingAvailable = heliumAvail * heliumCooling + cryoAvail * cryoCooling
                + oxygenAvail * oxygenCooling + waterAvail * waterCooling;

            float need = heatOut + heat * coolingRate * dt;
            float targetRemoval = Math.min(coolingAvailable, need);
            float removed = 0f;
            float usedUnits = 0f;
            float usedHe = 0f, usedCryo = 0f, usedOxy = 0f, usedWater = 0f;

            if(targetRemoval > removed && heliumAvail > 0.0001f){
                float take = Math.min(targetRemoval - removed, heliumAvail * heliumCooling);
                float used = take / heliumCooling;
                liquids.remove(DushnoLiquids.helium, used);
                usedHe += used;
                usedUnits += used;
                removed += take;
            }
            if(targetRemoval > removed && cryoAvail > 0.0001f){
                float take = Math.min(targetRemoval - removed, cryoAvail * cryoCooling);
                float used = take / cryoCooling;
                liquids.remove(Liquids.cryofluid, used);
                usedCryo += used;
                usedUnits += used;
                removed += take;
            }
            if(targetRemoval > removed && oxygenAvail > 0.0001f){
                float take = Math.min(targetRemoval - removed, oxygenAvail * oxygenCooling);
                float used = take / oxygenCooling;
                liquids.remove(DushnoLiquids.oxygen, used);
                usedOxy += used;
                usedUnits += used;
                removed += take;
            }
            if(targetRemoval > removed && waterAvail > 0.0001f){
                float take = Math.min(targetRemoval - removed, waterAvail * waterCooling);
                float used = take / waterCooling;
                liquids.remove(Liquids.water, used);
                usedWater += used;
                usedUnits += used;
                removed += take;
            }

            float instantUse = dt > 0.00001f ? usedUnits / dt : 0f;
            coolantUseRate += (instantUse - coolantUseRate) * Math.min(1f, delta() * 0.1f);

            float maxUsed = Math.max(Math.max(usedHe, usedCryo), Math.max(usedOxy, usedWater));
            if(maxUsed > 0.000001f){
                if(maxUsed == usedHe) activeCoolant = DushnoLiquids.helium;
                else if(maxUsed == usedCryo) activeCoolant = Liquids.cryofluid;
                else if(maxUsed == usedOxy) activeCoolant = DushnoLiquids.oxygen;
                else activeCoolant = Liquids.water;
            }else if(activeCoolant == null || liquids.get(activeCoolant) <= 0.0001f){
                Liquid best = null;
                float bestAmt = 0.0001f;
                if(heliumAvail > bestAmt){ best = DushnoLiquids.helium; bestAmt = heliumAvail; }
                if(cryoAvail > bestAmt){ best = Liquids.cryofluid; bestAmt = cryoAvail; }
                if(oxygenAvail > bestAmt){ best = DushnoLiquids.oxygen; bestAmt = oxygenAvail; }
                if(waterAvail > bestAmt){ best = Liquids.water; bestAmt = waterAvail; }
                activeCoolant = best;
            }

            heat += heatOut - removed;
            if(!burning) heat = Math.max(0f, heat - passiveCooling * dt);
            heat = Mathf.clamp(heat);

            // 3. Overheat warning + meltdown.
            if(heat > smokeThreshold){
                float smoke = 1f + (heat - smokeThreshold) / (1f - smokeThreshold);
                if(Mathf.chance(smoke / 20f * delta())){
                    Fx.reactorsmoke.at(x + Mathf.range(size * 4f), y + Mathf.range(size * 4f));
                }
            }
            if(heat >= 0.999f){
                kill();
                return;
            }

            // 4. Plasma output: if it cannot be drained, the buffer fills up and the reactor explodes.
            if(plasmaOutput != null){
                dumpLiquid(plasmaOutput);
                float room = plasmaBufferCap - liquids.get(plasmaOutput);
                float add = Math.min(Math.max(productionEfficiency, 0f) * delta() * plasmaOutputRate, Math.max(0f, room));
                if(add > 0f){
                    liquids.add(plasmaOutput, add);
                }
                if(liquids.get(plasmaOutput) >= plasmaBufferCap - 0.01f){
                    kill();
                    return;
                }
            }
        }

        @Override
        public void drawLight(){
            super.drawLight();
            if(warmup > 0.01f || heat > 0.01f || (plasmaOutput != null && liquids.get(plasmaOutput) > 0.01f)){
                Drawf.light(x, y, (55f + 30f * heat + Mathf.absin(8f, 5f)) * size, Color.valueOf("d6f7ff").cpy().lerp(Color.scarlet, heat), 0.45f * Math.max(warmup, heat));
            }
        }

        @Override
        public double sense(LAccess sensor){
            if(sensor == LAccess.heat) return heat;
            return super.sense(sensor);
        }

        @Override
        public byte version(){
            return 2;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(heat);
            write.f(burnProgress);
            write.f(warmup);
            write.f(totalProgress);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 2){
                heat = read.f();
                burnProgress = read.f();
                warmup = read.f();
                totalProgress = read.f();
            }else{
                heat = 0f;
                burnProgress = 0f;
                warmup = 0f;
                totalProgress = 0f;
            }
        }
    }
}
