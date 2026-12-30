package dushno.world.blocks.power;

import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.struct.ObjectMap;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.gen.Building;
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

import dushno.content.DushnoLiquids;

/**
 * Nuclear reactor with a thermal model:
 * <ul>
 *     <li>Items (fuel and graphite) are stored as whole units in the normal item module. Fuel items and
 *     graphite are burned in cycles (1 fuel + 2 graphite per itemDuration).</li>
 *     <li>Heat generation depends on the fuel type and on the amount of fuel stored in the reactor.</li>
 *     <li>Coolant liquids/gases absorb different amounts of heat per unit of volume: water is weakest,
 *     oxygen and cryofluid are stronger, liquid helium is the strongest. Cooling capacity per tick is
 *     taken from the coolant actually present in the buffer: if it covers the heat output, only the
 *     necessary amount is consumed; otherwise all stored coolant is used and heat grows by
 *     (heat output - absorbed heat).</li>
 *     <li>If the reactor is running without enough coolant (e.g. the water supply is cut), heat rises to 100%
 *     and the reactor explodes, leaving a lethal radioactive meltdown field.</li>
 * </ul>
 */
public class ThermalReactor extends PowerGenerator{
    public static class FuelStats{
        public final String name;
        public final float heat;
        public final float power;
        public final int rank;

        public FuelStats(String name, float heat, float power, int rank){
            this.name = name;
            this.heat = heat;
            this.power = power;
            this.rank = rank;
        }
    }

    /** Ticks needed to burn one fuel item at normal speed. */
    public float itemDuration = 360f;
    /** Heat fraction per second produced by a full load of uranium-235 (the baseline fuel). */
    public float baseHeatRate = 0.11f;
    /** Heat fraction per second removed passively (no fuel burning, no coolant). */
    public float passiveCooling = 0.006f;
    /** Extra cooling speed (per second) applied to already accumulated heat while coolant is present. */
    public float coolingRate = 0.25f;
    /** Heat fraction removed per liquid unit of water / oxygen / cryofluid / liquid helium. */
    public float waterCooling = 0.02f, oxygenCooling = 0.035f, cryoCooling = 0.05f, heliumCooling = 0.065f;
    /**
     * Storage quotas inside the shared liquid buffer. They prevent one liquid (an old coolant, excess water,
     * or accumulated radioactive water output) from filling the whole buffer and blocking the others.
     * Max total: coolantTotalCap (16) + outputLiquidCap (16) = 32 <= liquidCapacity (40).
     */
    public float coolantPerLiquidCap = 8f, coolantTotalCap = 16f, outputLiquidCap = 16f;
    /** Graphite moderator consumed with every fuel item. */
    public int graphitePerFuel = 2, graphiteCapacity = 8;
    public float warmupSpeed = 0.04f;
    public float smokeThreshold = 0.35f;

    /** Steam emitted directly to adjacent accepting blocks. */
    public Liquid steam;
    public float steamOutput = 0.03f;
    /** Radioactive water produced while running. */
    public Liquid coolantOutput;
    public float coolantOutputRate = 0.00833f;

    public final ObjectMap<String, FuelStats> fuelStats = new ObjectMap<>();
    public final FuelStats defaultFuel = new FuelStats("default", 0.8f, 0.8f, 0);

    private static final Color coolantBarColor = Color.valueOf("83d6e8");
    private static final Color coolantUseColor = Color.valueOf("ff7a6e");

    public static final Stat fuelStat = new Stat("dushno-reactor-fuel");
    public static final Stat coolantStat = new Stat("dushno-reactor-coolant");
    public static final Stat bufferStat = new Stat("dushno-reactor-buffer");

    public ThermalReactor(String name){
        super(name);
        hasItems = true;
        hasLiquids = true;
        itemCapacity = 40;
        liquidCapacity = 40;
        emitLight = true;
        rebuildable = false;
        warmupSpeed = 0.04f;

        // Fuel properties by content name (resolved lazily; names are stable).
        addFuel("dushno-uranium-235", 1.0f, 1.0f, 5);
        addFuel("dushno-plutonium", 1.75f, 1.35f, 4);
        addFuel("thorium", 0.9f, 0.85f, 2);
        addFuel("dushno-uranium-238", 0.5f, 0.6f, 1);
    }

    private void addFuel(String name, float heat, float power, int rank){
        fuelStats.put(name, new FuelStats(name, heat, power, rank));
    }

    public int fuelCapacity(){
        return Math.max(1, itemCapacity - graphiteCapacity);
    }

    public FuelStats statsFor(Item item){
        return item == null ? defaultFuel : fuelStats.get(item.name, defaultFuel);
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.productionTime, itemDuration / 60f, StatUnit.seconds);
        stats.add(fuelStat, (StatValue)cell -> cell.table(t -> {
            t.left();
            addFuelRow(t, Vars.content.item("dushno-uranium-235"));
            addFuelRow(t, Vars.content.item("dushno-plutonium"));
            addFuelRow(t, Items.thorium);
            addFuelRow(t, Vars.content.item("dushno-uranium-238"));
            t.add("[lightgray]" + Core.bundle.format("stat.dushno-reactor-fuel-note", graphitePerFuel) + "[]").left().width(330f).wrap();
        }).left());
        stats.add(coolantStat, (StatValue)cell -> cell.table(t -> {
            t.left();
            addCoolantRow(t, Liquids.water, waterCooling);
            addCoolantRow(t, DushnoLiquids.oxygen, oxygenCooling);
            addCoolantRow(t, Liquids.cryofluid, cryoCooling);
            addCoolantRow(t, DushnoLiquids.helium, heliumCooling);
        }).left());
        stats.add(bufferStat, (StatValue)cell -> cell.table(t -> {
            t.left();
            addBufferRow(t, Liquids.water, coolantPerLiquidCap);
            addBufferRow(t, DushnoLiquids.oxygen, coolantPerLiquidCap);
            addBufferRow(t, Liquids.cryofluid, coolantPerLiquidCap);
            addBufferRow(t, DushnoLiquids.helium, coolantPerLiquidCap);
            t.add("[lightgray]" + Core.bundle.format("dushno-reactor-buffer-coolant-total", Strings.autoFixed(coolantTotalCap, 0)) + "[]").left().width(330f).wrap().row();
            if(coolantOutput != null) addBufferRow(t, coolantOutput, outputLiquidCap);
            t.add("[lightgray]" + Core.bundle.format("dushno-reactor-buffer-total", Strings.autoFixed(liquidCapacity, 0)) + "[]").left().width(330f).wrap();
        }).left());
        if(coolantOutput != null){
            stats.add(Stat.output, (StatValue)cell -> cell.table(t -> {
                t.left();
                t.image(coolantOutput.uiIcon).size(20f).padRight(4f);
                t.add("[lightgray]" + coolantOutput.localizedName + " " + Strings.autoFixed(coolantOutputRate * 60f, 2) + " " + StatUnit.liquidUnits.localized() + StatUnit.perSecond.localized() + "[]").left();
            }).left());
        }
        if(steam != null){
            stats.add(Stat.output, (StatValue)cell -> cell.table(t -> {
                t.left();
                t.image(steam.uiIcon).size(20f).padRight(4f);
                t.add("[lightgray]" + steam.localizedName + " " + Strings.autoFixed(steamOutput * 60f, 2) + " " + StatUnit.liquidUnits.localized() + StatUnit.perSecond.localized() + "[]").left();
            }).left());
        }
    }

    private void addFuelRow(Table table, Item item){
        if(item == null) return;
        FuelStats fs = statsFor(item);
        table.image(item.uiIcon).size(20f).padRight(4f);
        table.add(item.localizedName + "  [lightgray]" + Core.bundle.format("stat.dushno-reactor-fuel-info", Strings.autoFixed(fs.heat, 2), Strings.autoFixed(fs.power, 2)) + "[]").left().width(330f).wrap();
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
        // Do not use the default dynamic "liquid" bar: coolant and radioactive water get separate bars.
        removeBar("liquid");
        addBar("heat", (ThermalReactorBuild entity) -> new Bar("bar.heat", Pal.lightOrange, () -> entity.heat));
        // Volume bars show only the liquid name + its color; the bar fill itself is the amount (relative to liquidCapacity).
        // Each liquid bar is scaled to its own buffer quota (documented in the Fluid buffer stat).
        addBar("coolant", (ThermalReactorBuild entity) -> new Bar(
            () -> entity.activeCoolant != null ? entity.activeCoolant.localizedName : Core.bundle.get("stat.dushno-reactor-coolant"),
            () -> entity.activeCoolant != null ? entity.activeCoolant.color : coolantBarColor,
            () -> entity.activeCoolant == null ? 0f : Mathf.clamp(entity.liquids.get(entity.activeCoolant) / coolantPerLiquidCap)
        ));
        addBar("coolantUse", (ThermalReactorBuild entity) -> new Bar(
            () -> Core.bundle.format("dushno-reactor-coolant-use", Strings.autoFixed(entity.coolantUseRate, 2)),
            () -> coolantUseColor,
            () -> Mathf.clamp(entity.coolantUseRate / 10f)
        ));
        if(coolantOutput != null){
            addBar("radioactiveWater", (ThermalReactorBuild entity) -> new Bar(
                () -> coolantOutput.localizedName,
                () -> coolantOutput.color,
                () -> Mathf.clamp(entity.liquids.get(coolantOutput) / outputLiquidCap)
            ));
        }
    }

    public class ThermalReactorBuild extends GeneratorBuild{
        public float heat;
        public float burnProgress;
        public float warmup;
        public float totalProgress;
        /** Smoothed coolant consumption in liquid units per second (for the coolant bar). */
        public float coolantUseRate;
        /** Coolant currently doing the cooling (for the coolant bar label and color). */
        public Liquid activeCoolant;

        /** Number of radioactive fuel items currently stored (whole items only). */
        public int totalFuel(){
            int total = 0;
            for(Item it : Vars.content.items()){
                if(it != null && it != Items.graphite && it.radioactivity > 0f){
                    total += items.get(it);
                }
            }
            return total;
        }

        public float warmup(){
            return warmup;
        }

        @Override
        public float totalProgress(){
            return totalProgress;
        }

        @Override
        public boolean shouldExplode(){
            return super.shouldExplode() || heat >= 0.999f;
        }

        @Override
        public int getMaximumAccepted(Item item){
            if(item == Items.graphite) return graphiteCapacity;
            if(item.radioactivity > 0f) return fuelCapacity();
            return 0;
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            if(item == Items.graphite) return items.get(item) < graphiteCapacity;
            if(item.radioactivity > 0f) return totalFuel() < fuelCapacity();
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
            return totalCoolants() + (coolantOutput != null ? liquids.get(coolantOutput) : 0f);
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid){
            if(!isCoolant(liquid)) return false;
            // Per-liquid and total coolant quotas keep the shared buffer from being clogged by a single liquid.
            return liquids.get(liquid) < coolantPerLiquidCap - 0.001f
                && totalCoolants() < coolantTotalCap - 0.001f
                && totalLiquids() < liquidCapacity - 0.001f;
        }

        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount){
            // Clamp incoming coolant to the quotas: pipes/tanks may try to push a big chunk at once.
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

            // 1. Pick the best available fuel item (whole items) and count all radioactive fuel items.
            Item fuel = null;
            FuelStats fs = null;
            int fuelCount = 0;
            for(Item it : Vars.content.items()){
                if(it == null || it == Items.graphite || it.radioactivity <= 0f) continue;
                int amt = items.get(it);
                if(amt <= 0) continue;
                fuelCount += amt;
                FuelStats cand = statsFor(it);
                if(fuel == null || cand.rank > fs.rank){
                    fuel = it;
                    fs = cand;
                }
            }

            boolean hasGraphite = items.get(Items.graphite) >= graphitePerFuel;
            boolean burning = enabled && fuel != null && hasGraphite;

            // 2. Burn 1 fuel item + 2 graphite per cycle.
            if(burning){
                burnProgress += delta() / itemDuration;
                if(burnProgress >= 1f){
                    burnProgress -= 1f;
                    items.remove(fuel, 1);
                    items.remove(Items.graphite, graphitePerFuel);
                }
            }else{
                burnProgress = Mathf.approach(burnProgress, 0f, delta() * 0.5f);
            }

            warmup = Mathf.approachDelta(warmup, burning ? 1f : 0f, warmupSpeed);
            totalProgress += warmup * Time.delta;
            productionEfficiency = burning ? fs.power : 0f;

            // 3. Thermal model:
            //    cooling capacity = sum of (stored coolant * its cooling power);
            //    if it covers the heat output (+ extra cooldown of stored heat), consume only the needed amount;
            //    otherwise consume all stored coolant and grow heat by (heat output - absorbed heat).
            float fullness = Mathf.clamp(fuelCount / (float)fuelCapacity(), 0f, 1f);
            float heatOut = burning ? baseHeatRate * fs.heat * fullness * dt : 0f;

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

            // Strongest coolants are used first (liquid helium -> cryofluid -> oxygen -> water).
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

            // Pick the coolant that did most of the cooling this tick; otherwise keep the last active one
            // while it is still stored, or fall back to the most abundant stored coolant.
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
            if(!burning){
                heat = Math.max(0f, heat - passiveCooling * dt);
            }
            heat = Mathf.clamp(heat);

            // 4. Warning smoke, then overheat explosion.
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

            // 5. Outputs: radioactive water into its own buffer quota + steam to neighbours.
            // If the output cannot be drained it simply stops accumulating at outputLiquidCap instead of
            // clogging the coolant part of the buffer or stopping the reactor.
            if(coolantOutput != null){
                dumpLiquid(coolantOutput);
                float add = Math.min(Math.max(productionEfficiency, 0f) * delta() * coolantOutputRate, Math.max(0f, outputLiquidCap - liquids.get(coolantOutput)));
                if(add > 0f){
                    liquids.add(coolantOutput, add);
                }
            }
            if(steam != null && steamOutput > 0f && productionEfficiency > 0.01f && warmup > 0.01f){
                float amount = steamOutput * productionEfficiency * delta();
                if(amount > 0f){
                    for(Building other : proximity){
                        if(other != null && other.acceptLiquid(this, steam)){
                            other.handleLiquid(this, steam, amount);
                            break;
                        }
                    }
                }
            }
        }

        @Override
        public void drawLight(){
            super.drawLight();
            float h = heat;
            if(warmup > 0.01f || h > 0.01f){
                Drawf.light(x, y, (55f + 25f * h + Mathf.absin(7f, 4f)) * size, Color.valueOf("bffbff").cpy().lerp(Color.scarlet, h), 0.35f + 0.35f * h);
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
