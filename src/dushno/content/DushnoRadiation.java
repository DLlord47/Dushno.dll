package dushno.content;

import arc.Events;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Mathf;
import arc.struct.ObjectFloatMap;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.entities.Effect;
import mindustry.game.EventType.BlockDestroyEvent;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.blocks.power.PowerGenerator.GeneratorBuild;

/**
 * Radiation field system.
 * Sources emit a field: radius (tiles) = 3 + 1.2 * strength, intensity(d) = strength * (1 - d / R)^2.
 * Reactors (radioactive, plasma, vanilla thorium) emit only a very weak field while active (scaled by warmup).
 * Stored radioactive items add strength to non-reactor buildings.
 * Field damages units (armor-piercing) and slowly destroys electronics (power blocks, except the source itself).
 * Lead walls attenuate the field behind them (each wall tile multiplies it by leadWallAttenuation).
 * Destroyed radioactive / thorium reactors leave radioactive wreck tiles with a strong, decaying meltdown field.
 */
public class DushnoRadiation{
    public static boolean enabled = true;
    public static float unitDamagePerSecond = 1.2f;
    public static float electronicsDamagePerSecond = 0.6f;
    public static float itemStrengthFactor = 0.08f;
    public static float maxItemStrength = 6f;
    /** Strength per radioactivity of an item carried by a unit (very weak). */
    public static float unitItemFactor = 0.06f;
    public static float leadWallAttenuation = 0.25f;
    public static float largeWallAttenuation = 0.08f;
    /** Radolite walls: lead walls are already strong, radolite shields are stronger still. */
    public static float radoliteWallAttenuation = 0.12f;
    public static float largeRadoliteWallAttenuation = 0.03f;
    /** Below this field intensity wreck tiles become breakable (and stay hot/unbreakable above it). */
    public static float wreckBreakThreshold = 0.6f;

    /** Base strengths (for reactors this is the maximum while fully active). */
    public static final float REACTOR_RADIOACTIVE = 2.5f;
    public static final float REACTOR_PLASMA = 3.0f;
    public static final float REACTOR_THORIUM = 1.2f;
    public static final float REACTOR_FUSION = 5.0f;
    /** Meltdown wreck fields. */
    /** Nuclear reactor meltdown: ~2.5x the old strength (26 -> 64), radius ~80 tiles, lasts 3 minutes. */
    public static final float WRECK_STRENGTH_RADIOACTIVE = 64f;
    public static final float WRECK_STRENGTH_THORIUM = 45f;
    public static final float WRECK_STRENGTH_FUSION = 80f;
    public static final float WRECK_STRENGTH_PLASMA = 56f;
    public static final float WRECK_LIFETIME_RADIOACTIVE = 60f * 180f;
    public static final float WRECK_LIFETIME_THORIUM = 60f * 120f;
    public static final float WRECK_LIFETIME_FUSION = 60f * 180f;
    public static final float WRECK_LIFETIME_PLASMA = 60f * 150f;

    private static final ObjectFloatMap<String> baseStrength = new ObjectFloatMap<>();
    private static boolean inited;
    private static float timer, fxTimer;

    private static class Meltdown{
        float x, y, strength, elapsed, lifetime;
    }

    private static final Seq<Meltdown> meltdowns = new Seq<>();

    private static final Color moteColor = Color.valueOf("b7ff4a");

    /** Faint green motes marking the radiation field. */
    public static final Effect motes = new Effect(90f, e -> {
        Draw.color(moteColor);
        Draw.alpha(0.2f * e.fout());
        Fill.circle(e.x, e.y, 1.0f + e.fin() * 2.0f);
    });

    /** Stronger, brighter motes for meltdowns. */
    public static final Effect hotMotes = new Effect(80f, e -> {
        Draw.color(moteColor);
        Draw.alpha(0.34f * e.fout());
        Fill.circle(e.x, e.y, 1.6f + e.fin() * 2.8f);
    });

    private static void init(){
        if(inited) return;
        inited = true;
        add("dushno-radioactive-reactor", REACTOR_RADIOACTIVE);
        add("dushno-plasma-reactor", REACTOR_PLASMA);
        add("thorium-reactor", REACTOR_THORIUM);
        add("dushno-fusion-reactor", REACTOR_FUSION);
        add("dushno-uranium-enricher", 4f);
        add("dushno-plutonium-breeder", 6f);
    }

    private static void add(String name, float strength){
        Block b = Vars.content.block(name);
        if(b != null) baseStrength.put(name, strength);
    }

    public static void register(){
        Events.on(BlockDestroyEvent.class, DushnoRadiation::onBlockDestroyed);
    }

    public static boolean isRadioactive(Block block){
        init();
        return block != null && baseStrength.containsKey(block.name);
    }

    private static boolean isReactor(Block block){
        return block != null && (block.name.equals("dushno-radioactive-reactor") || block.name.equals("dushno-plasma-reactor") || block.name.equals("thorium-reactor") || block.name.equals("dushno-fusion-reactor"));
    }

    /** Enricher/breeder emit only while they hold radioactive resources; a bit more while actually working. */
    private static boolean isWorkerRadiator(Block block){
        return block != null && (block.name.equals("dushno-uranium-enricher") || block.name.equals("dushno-plutonium-breeder"));
    }

    /** 0..1 activity of a reactor; 0 if it is not running. */
    public static float activity(Building b){
        if(b instanceof GeneratorBuild){
            return Mathf.clamp(((GeneratorBuild)b).warmup());
        }
        return 0f;
    }

    /** Radiation strength of a building: base block strength (reactors only while active) + stored radioactive items (not for reactors). */
    public static float strength(Building b){
        init();
        if(b == null || b.block == null) return 0f;
        float s = baseStrength.get(b.block.name, 0f);
        if(isReactor(b.block)){
            return s * activity(b);
        }
        float sum = 0f;
        if(b.items != null && !(b.block instanceof mindustry.world.blocks.storage.CoreBlock)){
            for(Item item : Vars.content.items()){
                int amt = b.items.get(item);
                if(amt > 0 && item.radioactivity > 0f) sum += item.radioactivity * amt;
            }
        }
        if(isWorkerRadiator(b.block)){
            // No radioactive resources inside -> no radiation at all.
            if(sum <= 0.0001f) return 0f;
            // Working (consuming inputs) is at full strength; just holding resources is 60%.
            boolean working = b.enabled && b.efficiency > 0.01f;
            s *= working ? 1f : 0.6f;
        }
        // stored radioactive items emit a very weak field even in logistics blocks (conveyors, bridges, etc.)
        if(sum > 0f){
            s += Math.min(sum * itemStrengthFactor, maxItemStrength);
        }
        return s;
    }

    public static float radiusTiles(float s){
        return 3f + 1.2f * s;
    }

    public static float intensity(float s, float distWorld, float radiusWorld){
        if(distWorld >= radiusWorld) return 0f;
        float f = 1f - distWorld / radiusWorld;
        return s * f * f;
    }

    /** Multiplier for a shielding wall block, or -1 if the block is not a radiation shield. */
    private static float wallAttenuation(Block b){
        if(b == null) return -1f;
        if(b == DushnoBlocks.largeRadoliteWall) return largeRadoliteWallAttenuation;
        if(b == DushnoBlocks.radoliteWall) return radoliteWallAttenuation;
        if(b == DushnoBlocks.largeLeadWall) return largeWallAttenuation;
        if(b == DushnoBlocks.leadWall) return leadWallAttenuation;
        return -1f;
    }

    /** Multiplier from shielding walls (lead / radolite) standing between the two points (1 = no walls). */
    public static float shieldFactor(float sx, float sy, float tx, float ty){
        if(DushnoBlocks.leadWall == null) return 1f;
        float dx = tx - sx, dy = ty - sy;
        float len = (float)Math.sqrt(dx * dx + dy * dy);
        if(len < 1f) return 1f;
        float step = Vars.tilesize * 0.5f;
        int steps = (int)(len / step);
        if(steps <= 0) return 1f;
        float factor = 1f;
        Object lastWall = null;
        for(int i = 1; i < steps; i++){
            float px = sx + dx * i / steps, py = sy + dy * i / steps;
            Tile tile = Vars.world.tileWorld(px, py);
            if(tile == null) continue;
            float att = wallAttenuation(tile.block());
            if(att < 0f) continue;
            Object key = tile.build != null ? tile.build : tile;
            if(key == lastWall) continue;
            lastWall = key;
            factor *= att;
        }
        return factor;
    }

    /** Current intensity of the meltdown fields (wrecks) at a world position. */
    public static float meltdownIntensityAt(float x, float y){
        float max = 0f;
        for(int i = 0; i < meltdowns.size; i++){
            Meltdown m = meltdowns.get(i);
            float s = m.strength * meltdownFactor(m);
            if(s <= 0.01f) continue;
            float rw = radiusTiles(s) * Vars.tilesize;
            float I = intensity(s, Mathf.dst(x, y, m.x, m.y), rw);
            if(I <= 0.01f) continue;
            I *= shieldFactor(m.x, m.y, x, y);
            if(I > max) max = I;
        }
        return max;
    }

    /** Wreck tiles can be broken only when the radiation at their position has decayed enough. */
    public static boolean wreckBreakable(Tile tile){
        if(tile == null || Vars.world == null) return true;
        float x = tile.worldx(), y = tile.worldy();
        return meltdownIntensityAt(x, y) < wreckBreakThreshold;
    }

    private static boolean isElectronics(Block block){
        return block != null && (block.hasPower || block.outputsPower || block.conductivePower);
    }

    private static void damageAt(float sx, float sy, float s, float dt){
        float rw = radiusTiles(s) * Vars.tilesize;

        for(Unit u : Groups.unit){
            if(u == null || u.dead() || u.health <= 0f) continue;
            float d = Mathf.dst(u.x, u.y, sx, sy);
            float I = intensity(s, d, rw);
            if(I <= 0.01f) continue;
            I *= shieldFactor(sx, sy, u.x, u.y);
            if(I > 0.001f) u.damagePierce(I * unitDamagePerSecond * dt);
        }

        for(Building o : Groups.build){
            if(o == null || o.dead() || o.health <= 0f) continue;
            if(Mathf.dst(o.x, o.y, sx, sy) < 0.5f) continue; // do not damage the source itself
            if(!isElectronics(o.block)) continue;
            float I = intensity(s, Mathf.dst(o.x, o.y, sx, sy), rw);
            if(I <= 0.01f) continue;
            I *= shieldFactor(sx, sy, o.x, o.y);
            if(I > 0.001f) o.damage(I * electronicsDamagePerSecond * dt);
        }
    }

    // ---------------- meltdown wrecks ----------------

    public static void onBlockDestroyed(BlockDestroyEvent e){
        if(!enabled || e == null || e.tile == null) return;
        Building b = e.tile.build;
        if(b == null || b.block == null) return;
        String name = b.block.name;
        float strength, lifetime;
        if(name.equals("dushno-radioactive-reactor")){
            strength = WRECK_STRENGTH_RADIOACTIVE;
            lifetime = WRECK_LIFETIME_RADIOACTIVE;
        }else if(name.equals("thorium-reactor")){
            strength = WRECK_STRENGTH_THORIUM;
            lifetime = WRECK_LIFETIME_THORIUM;
        }else if(name.equals("dushno-fusion-reactor")){
            strength = WRECK_STRENGTH_FUSION;
            lifetime = WRECK_LIFETIME_FUSION;
        }else if(name.equals("dushno-plasma-reactor")){
            strength = WRECK_STRENGTH_PLASMA;
            lifetime = WRECK_LIFETIME_PLASMA;
        }else{
            return;
        }
        float x = b.x, y = b.y;
        Team team = b.team;
        Meltdown m = new Meltdown();
        m.x = x; m.y = y; m.strength = strength; m.elapsed = 0f; m.lifetime = lifetime;
        meltdowns.add(m);
        // tiles of the reactor are removed right after this event; place wreck tiles on the next tick
        Time.run(1f, () -> placeWreck(x, y, team));
    }

    private static void placeWreck(float x, float y, Team team){
        Block wreck = DushnoBlocks.radioactiveWreck;
        if(wreck == null || Vars.world == null) return;
        Tile center = Vars.world.tileWorld(x, y);
        if(center == null) return;
        tryPlaceWreck(center, wreck, team);
        for(int i = 0; i < 4; i++){
            int dx = Mathf.random(-1, 1), dy = Mathf.random(-1, 1);
            if(dx == 0 && dy == 0) continue;
            Tile t = Vars.world.tile(center.x + dx, center.y + dy);
            if(t != null && Mathf.chance(0.75f)) tryPlaceWreck(t, wreck, team);
        }
    }

    private static void tryPlaceWreck(Tile t, Block wreck, Team team){
        if(t.block() == Blocks.air){
            t.setBlock(wreck, team);
        }
    }

    public static void addMeltdown(float x, float y, float strength, float lifetime){
        Meltdown m = new Meltdown();
        m.x = x; m.y = y; m.strength = strength; m.elapsed = 0f; m.lifetime = lifetime;
        meltdowns.add(m);
    }

    /** 0..1 remaining factor of a meltdown field (decays faster as time passes). */
    private static float meltdownFactor(Meltdown m){
        float f = 1f - m.elapsed / m.lifetime;
        if(f <= 0f) return 0f;
        return f * f;
    }

    // ---------------- update ----------------

    public static void update(){
        if(!enabled || !Vars.state.isGame() || Vars.net.client() || Groups.build == null) return;
        float delta = Time.delta;
        timer += delta;
        fxTimer += delta;
        if(timer >= 15f){
            float dt = timer / 60f;
            timer = 0f;
            step(dt);
        }
        if(fxTimer >= 9f){
            fxTimer = 0f;
            visuals();
        }
    }

    private static void step(float dt){
        init();
        // hot wrecks cannot be broken or damaged: keep their health full while the local field is strong
        Block wreck = DushnoBlocks.radioactiveWreck;
        if(wreck != null){
            for(Building o : Groups.build){
                if(o == null || o.dead() || o.block != wreck) continue;
                if(meltdownIntensityAt(o.x, o.y) >= wreckBreakThreshold){
                    o.health = o.maxHealth;
                }
            }
        }
        for(Building src : Groups.build){
            if(src == null || src.dead()) continue;
            float s = strength(src);
            if(s <= 0.05f) continue;
            damageAt(src.x, src.y, s, dt);
        }
        for(int i = meltdowns.size - 1; i >= 0; i--){
            Meltdown m = meltdowns.get(i);
            m.elapsed += dt * 60f;
            float s = m.strength * meltdownFactor(m);
            if(s <= 0.05f){
                meltdowns.remove(i);
                continue;
            }
            damageAt(m.x, m.y, s, dt);
        }
        // very weak radiation from radioactive items carried by units
        for(Unit u : Groups.unit){
            if(u == null || u.dead() || u.stack == null || u.stack.item == null || u.stack.amount <= 0) continue;
            float radio = u.stack.item.radioactivity;
            if(radio <= 0f) continue;
            float s = radio * u.stack.amount * unitItemFactor;
            if(s > 0.01f) damageAt(u.x, u.y, s, dt);
        }
    }

    private static void visuals(){
        if(Vars.headless) return;
        for(Building src : Groups.build){
            if(src == null || src.dead() || !isRadioactive(src.block)) continue;
            float s = strength(src);
            if(s <= 0.05f) continue;
            float rw = radiusTiles(s) * Vars.tilesize;
            int n = Mathf.clamp((int)(s / 1.0f), 2, 4);
            for(int i = 0; i < n; i++){
                float ang = Mathf.random(360f);
                float dist = Mathf.random(0.15f, 0.75f) * rw;
                motes.at(src.x + Mathf.cosDeg(ang) * dist, src.y + Mathf.sinDeg(ang) * dist);
            }
        }
        for(Meltdown m : meltdowns){
            float f = meltdownFactor(m);
            if(f <= 0.01f) continue;
            float s = m.strength * f;
            float rw = radiusTiles(s) * Vars.tilesize;
            int n = Mathf.clamp((int)(s / 3f), 3, 8);
            for(int i = 0; i < n; i++){
                float ang = Mathf.random(360f);
                float dist = Mathf.random(0.05f, 0.8f) * rw;
                hotMotes.at(m.x + Mathf.cosDeg(ang) * dist, m.y + Mathf.sinDeg(ang) * dist);
            }
        }
    }
}
