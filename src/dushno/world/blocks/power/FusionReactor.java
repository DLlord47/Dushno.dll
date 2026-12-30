package dushno.world.blocks.power;

import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Fx;
import mindustry.content.Liquids;
import mindustry.entities.Effect;
import mindustry.gen.Building;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.logic.LAccess;
import mindustry.type.Liquid;
import mindustry.ui.Bar;
import mindustry.world.blocks.power.PowerGenerator;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValue;

import dushno.content.DushnoLiquids;

/**
 * D-T fusion reactor with a thermal model.
 * <p>
 * Fuel: deuterium + tritium, consumed continuously while running (D + T -> He-4 + n + 17.6 MeV).
 * The helium-4 ash is exhausted as gaseous helium; steam is sent to adjacent blocks.
 * <p>
 * Cooling: water / oxygen / cryofluid / helium are stored in the liquid buffer and each unit can absorb
 * a different amount of heat. Every tick the cooling capacity is computed from the coolant actually
 * stored: if it covers the heat output (plus extra cooling of accumulated heat), only the necessary
 * amount of coolant is consumed; otherwise all stored coolant is used and heat grows by the deficit.
 * If the reactor runs without enough coolant, heat rises to 100% and the reactor melts down.
 * The meltdown itself is deliberately weak and non-destructive, but leaves a very strong radioactive wreck.
 */
public class FusionReactor extends PowerGenerator{
    /** Fuel consumption per tick at full burn. */
    public float deuteriumRate = 6f / 60f, tritiumRate = 4f / 60f;
    /** Heat fraction per second at full burn. */
    public float baseHeatRate = 0.09f;
    /** Heat fraction per second removed passively (no burn, no coolant). */
    public float passiveCooling = 0.008f;
    /** Extra cooling speed (per second) for accumulated heat while coolant is present. */
    public float coolingRate = 0.25f;
    /** Heat fraction removed per liquid unit of water / oxygen / cryofluid / helium. */
    public float waterCooling = 0.02f, oxygenCooling = 0.035f, cryoCooling = 0.05f, heliumCooling = 0.065f;
    /**
     * Storage quotas inside the shared liquid buffer: each fuel/coolant has its own small buffer, so excess
     * coolant can never fill the whole buffer and block deuterium/tritium (or vice versa).
     * Max total: fuel 10+10 + coolant 16 = 36 <= liquidCapacity (40).
     */
    public float fuelPerLiquidCap = 10f, coolantPerLiquidCap = 8f, coolantTotalCap = 16f;
    public float warmupSpeed = 0.002f, warmupExponent = 5f;
    public float smokeThreshold = 0.25f;

    public Liquid steam;
    public float steamOutput = 15f / 60f;
    public Liquid heliumOutput;
    public float heliumOutputRate = 1f / 60f;
    public Effect generateEffect = Fx.none;
    public float effectChance = 0.01f, generateEffectRange = 3f;

    private static final Color coolantBarColor = Color.valueOf("83d6e8");
    private static final Color coolantUseColor = Color.valueOf("ff7a6e");

    public FusionReactor(String name){
        super(name);
        hasLiquids = hasPower = true;
        hasItems = false;
        liquidCapacity = 40;
        emitLight = true;
        rebuildable = false;

        // Weak, non-destructive meltdown: only the reactor itself is destroyed (and its radioactive wreck remains).
        explodeEffect = Fx.smokeCloud;
        explodeSound = Sounds.explosionDull;
        explosionDamage = 0;
        explosionRadius = 0;
        explosionBreaksProps = false;
        explosionFireballs = 0;
        explosionPuddles = 0;
        explosionShake = 0f;
        explosionScorchSize = 0;
        explosionMinWarmup = 0f;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(ThermalReactor.fuelStat, (StatValue)cell -> cell.table(t -> {
            t.left();
            addFuelRow(t, DushnoLiquids.deuterium, deuteriumRate * 60f);
            addFuelRow(t, DushnoLiquids.tritium, tritiumRate * 60f);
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
            addBufferRow(t, DushnoLiquids.deuterium, fuelPerLiquidCap);
            addBufferRow(t, DushnoLiquids.tritium, fuelPerLiquidCap);
            addBufferRow(t, Liquids.water, coolantPerLiquidCap);
            addBufferRow(t, DushnoLiquids.oxygen, coolantPerLiquidCap);
            addBufferRow(t, Liquids.cryofluid, coolantPerLiquidCap);
            addBufferRow(t, DushnoLiquids.helium, coolantPerLiquidCap);
            t.add("[lightgray]" + Core.bundle.format("dushno-reactor-buffer-coolant-total", Strings.autoFixed(coolantTotalCap, 0)) + "[]").left().width(330f).wrap().row();
            t.add("[lightgray]" + Core.bundle.format("dushno-reactor-buffer-total", Strings.autoFixed(liquidCapacity, 0)) + "[]").left().width(330f).wrap();
        }).left());
        if(heliumOutput != null){
            stats.add(Stat.output, (StatValue)cell -> cell.table(t -> {
                t.left();
                t.image(heliumOutput.uiIcon).size(20f).padRight(4f);
                t.add("[lightgray]" + heliumOutput.localizedName + " " + Strings.autoFixed(heliumOutputRate * 60f, 2) + " " + StatUnit.liquidUnits.localized() + StatUnit.perSecond.localized() + "[]").left();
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

    private void addFuelRow(Table table, Liquid liquid, float rate){
        if(liquid == null) return;
        table.image(liquid.uiIcon).size(20f).padRight(4f);
        table.add(liquid.localizedName + "  [lightgray]" + Strings.autoFixed(rate, 2) + " " + StatUnit.liquidUnits.localized() + StatUnit.perSecond.localized() + "[]").left().width(330f).wrap();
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
        // Replace the default dynamic "liquid" bar with explicit fuel and coolant bars.
        removeBar("liquid");
        addBar("heat", (FusionReactorBuild entity) -> new Bar("bar.heat", Pal.lightOrange, () -> entity.heat));
        // Volume bars show only the liquid name + its color; each bar is scaled to its own buffer quota
        // (documented in the Fluid buffer stat).
        if(DushnoLiquids.deuterium != null){
            addBar("deuterium", (FusionReactorBuild entity) -> new Bar(
                () -> DushnoLiquids.deuterium.localizedName,
                () -> DushnoLiquids.deuterium.color,
                () -> Mathf.clamp(entity.liquids.get(DushnoLiquids.deuterium) / fuelPerLiquidCap)
            ));
        }
        if(DushnoLiquids.tritium != null){
            addBar("tritium", (FusionReactorBuild entity) -> new Bar(
                () -> DushnoLiquids.tritium.localizedName,
                () -> DushnoLiquids.tritium.color,
                () -> Mathf.clamp(entity.liquids.get(DushnoLiquids.tritium) / fuelPerLiquidCap)
            ));
        }
        addBar("coolant", (FusionReactorBuild entity) -> new Bar(
            () -> entity.activeCoolant != null ? entity.activeCoolant.localizedName : Core.bundle.get("stat.dushno-reactor-coolant"),
            () -> entity.activeCoolant != null ? entity.activeCoolant.color : coolantBarColor,
            () -> entity.activeCoolant == null ? 0f : Mathf.clamp(entity.liquids.get(entity.activeCoolant) / coolantPerLiquidCap)
        ));
        addBar("coolantUse", (FusionReactorBuild entity) -> new Bar(
            () -> Core.bundle.format("dushno-reactor-coolant-use", Strings.autoFixed(entity.coolantUseRate, 2)),
            () -> coolantUseColor,
            () -> Mathf.clamp(entity.coolantUseRate / 10f)
        ));
    }

    public class FusionReactorBuild extends GeneratorBuild{
        public float heat;
        public float warmup;
        public float totalProgress;
        /** Smoothed coolant consumption in liquid units per second (for the coolant bar). */
        public float coolantUseRate;
        /** Coolant currently doing the cooling (for the coolant bar label and color). */
        public Liquid activeCoolant;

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

        private boolean isCoolant(Liquid liquid){
            return liquid != null && (liquid == Liquids.water || liquid == Liquids.cryofluid
                || liquid == DushnoLiquids.oxygen || liquid == DushnoLiquids.helium);
        }

        private float totalCoolants(){
            return liquids.get(Liquids.water) + liquids.get(Liquids.cryofluid)
                + liquids.get(DushnoLiquids.oxygen) + liquids.get(DushnoLiquids.helium);
        }

        private float totalLiquids(){
            return liquids.get(DushnoLiquids.deuterium) + liquids.get(DushnoLiquids.tritium) + totalCoolants();
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid){
            if(totalLiquids() >= liquidCapacity - 0.001f) return false;
            // Fuel: only up to fuelPerLiquidCap each, so fuel pipes always have reserved space.
            if(liquid == DushnoLiquids.deuterium || liquid == DushnoLiquids.tritium){
                return liquids.get(liquid) < fuelPerLiquidCap - 0.001f;
            }
            // Coolant: per-liquid and total coolant quotas; a single coolant cannot fill the whole buffer.
            if(isCoolant(liquid)){
                return liquids.get(liquid) < coolantPerLiquidCap - 0.001f
                    && totalCoolants() < coolantTotalCap - 0.001f;
            }
            return false;
        }

        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount){
            // Clamp incoming liquid to the quotas: pipes/tanks may try to push a big chunk at once.
            if(amount <= 0f) return;
            float capRoom = liquidCapacity - totalLiquids();
            float room;
            if(liquid == DushnoLiquids.deuterium || liquid == DushnoLiquids.tritium){
                room = Math.min(fuelPerLiquidCap - liquids.get(liquid), capRoom);
            }else if(isCoolant(liquid)){
                room = Math.min(coolantPerLiquidCap - liquids.get(liquid),
                    Math.min(coolantTotalCap - totalCoolants(), capRoom));
            }else{
                return;
            }
            if(room > 0f){
                liquids.add(liquid, Math.min(amount, room));
            }
        }

        @Override
        public void updateTile(){
            float dt = delta() / 60f;

            // 1. Burn deuterium + tritium continuously.
            float needDeut = deuteriumRate * delta();
            float needTrit = tritiumRate * delta();
            boolean burning = enabled
                && liquids.get(DushnoLiquids.deuterium) >= needDeut
                && liquids.get(DushnoLiquids.tritium) >= needTrit;

            if(burning){
                liquids.remove(DushnoLiquids.deuterium, needDeut);
                liquids.remove(DushnoLiquids.tritium, needTrit);
            }

            // impact-reactor style spin-up: power/outputs scale with warmup^warmupExponent.
            warmup = Mathf.lerpDelta(warmup, burning ? 1f : 0f, warmupSpeed);
            productionEfficiency = burning ? Mathf.pow(Mathf.clamp(warmup), warmupExponent) : 0f;
            totalProgress += warmup * Time.delta;
            if(burning && generateEffect != Fx.none && Mathf.chanceDelta(effectChance * Math.max(productionEfficiency, 0.2f))){
                generateEffect.at(x + Mathf.range(generateEffectRange), y + Mathf.range(generateEffectRange));
            }

            // 2. Thermal model (same rule as the nuclear reactor):
            //    cooling capacity = sum of (stored coolant * its cooling power);
            //    enough capacity -> consume only the needed amount; not enough -> consume all, heat += deficit.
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

            // Strongest coolant first: liquid helium -> cryofluid -> oxygen -> water.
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
            if(!burning) heat = Math.max(0f, heat - passiveCooling * dt);
            heat = Mathf.clamp(heat);

            // 3. Overheat warning and meltdown.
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

            // 4. Outputs: helium (D-T ash) and steam, directly to adjacent accepting blocks.
            // The D-T reaction is 2H + 3H -> 4He + n + 17.6 MeV, so helium output is physically justified.
            if(heliumOutput != null && heliumOutputRate > 0f && productionEfficiency > 0.01f && warmup > 0.01f){
                float amount = heliumOutputRate * productionEfficiency * delta();
                if(amount > 0f){
                    for(Building other : proximity){
                        if(other != null && other.acceptLiquid(this, heliumOutput)){
                            other.handleLiquid(this, heliumOutput, amount);
                            break;
                        }
                    }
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
            if(warmup > 0.01f || heat > 0.01f){
                Drawf.light(x, y, (55f + 30f * heat + Mathf.absin(10f, 5f)) * size, Color.valueOf("c8ffd8").cpy().lerp(Color.scarlet, heat), 0.45f * Math.max(warmup, heat));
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
            write.f(warmup);
            write.f(totalProgress);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 2){
                heat = read.f();
                warmup = read.f();
                totalProgress = read.f();
            }else{
                heat = 0f;
                warmup = 0f;
                totalProgress = 0f;
            }
        }
    }
}
