package dushno.expand.abilities;


import dushno.expand.effects.WarpParticleEffect;
import arc.Core;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.input.KeyCode;
import arc.math.Angles;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.ai.UnitCommand;
import mindustry.ai.UnitStance;
import mindustry.ai.types.CommandAI;
import mindustry.ai.types.MinerAI;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.abilities.Ability;
import mindustry.entities.part.DrawPart;
import mindustry.entities.units.UnitController;
import mindustry.gen.Groups;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.net.NetConnection;
import mindustry.net.Packet;
import mindustry.type.StatusEffect;

public class WarpAbility
extends Ability {
    public float warpMinWarmup = 15.0f;
    public float warpMinWarmupDistance = 800.0f;
    public float warpBaseWarmup = 15.0f;
    public float warpCooldown = 30.0f;
    public Seq<DrawPart> warpEndParts = new Seq();
    public Effect warpEndEffect = Fx.none;
    public Effect warpBeginEffect = Fx.none;
    public Sound warpSound = Sounds.none;
    public float warpSoundVolume = 2.0f;
    public float warpShake = 12.0f;
    public Color warpEffectColor = Color.valueOf((String)"00ffce");
    public Effect warpPrepareEffect = Fx.none;
    public float warpPrepareEffectChance = 0.1f;
    public float warpPrepareEffectSpread = 1.0f;
    public Color warpTrailColor1 = Color.valueOf((String)"00ffce").a(0.5f);
    public Color warpTrailColor2 = this.warpTrailColor1.cpy().mul(1.2f);
    public Color warpTrailColor3 = Color.white;
    public float warpTrailStroke = 20.0f;
    public float warpTrailLife = 30.0f;
    public StatusEffect warpStatus = StatusEffects.none;
    public boolean useAutoWarpEffect = true;
    public boolean commandAutoWarp = true;
    public float commandAutoWarpDistance = 480.0f;
    public boolean commandAutoWarpBoost = true;
    public float commandAutoWarpBoostDistance = 160.0f;
    public boolean commandAutoWarpPayload = true;
    public float commandAutoWarpPayloadDistance = 80.0f;
    public boolean commandAutoWarpSupport = true;
    public float commandAutoWarpSupportDistance = 120.0f;
    public boolean mobileAutoWarp = true;
    public float mobileAutoWarpDistance = 240.0f;
    public float mobileAutoWarpTime = 20.0f;
    private final KeyCode warpKey = KeyCode.altLeft;
    private final KeyCode warpBanKey = KeyCode.o;
    private float warpWarmup = 0.0f;
    private float warpCooldownTimer = 0.0f;
    private float wx;
    private float wy;
    private float wRot;
    private boolean rotAllowWarp = false;
    private boolean warpCharging = true;
    private boolean autoWarping = false;
    private float mobileAutoWarpTimer;
    private float mobileCamXLast;
    private float mobileCamYLast;
    private float warpLockTimer = 0.0f;
    private float warpLockX;
    private float warpLockY;

    public void addStats(Table t) {
        super.addStats(t);
        t.add((CharSequence)this.abilityStat("warpwarmup", new Object[]{Strings.autoFixed((float)(this.warpMinWarmup / 60.0f), (int)2), Strings.autoFixed((float)(this.warpMinWarmupDistance / 8.0f), (int)2)}));
        t.row();
        if (this.warpBaseWarmup > 0.0f) {
            t.add((CharSequence)this.abilityStat("warpbasewarmup", new Object[]{Strings.autoFixed((float)(this.warpBaseWarmup / 60.0f), (int)2)}));
            t.row();
        }
        t.add((CharSequence)this.abilityStat("warpcooldown", new Object[]{Strings.autoFixed((float)(this.warpCooldown / 60.0f), (int)2)}));
    }

    public boolean tryingWarp(Unit unit) {
        this.autoWarping = false;
        if (Vars.headless && unit.isPlayer()) {
            return false;
        }
        if (Vars.mobile && this.mobileAutoWarp && Core.settings.getBool("dushno-ve-mobile-auto-warp", false) && unit.isPlayer() && this.mobileAutoWarpTimer >= this.mobileAutoWarpTime && Mathf.dst2((float)unit.x, (float)unit.y, (float)Core.camera.position.x, (float)Core.camera.position.y) >= this.mobileAutoWarpDistance * this.mobileAutoWarpDistance) {
            this.wx = Core.camera.position.x;
            this.wy = Core.camera.position.y;
            this.autoWarping = true;
            return true;
        }
        if (!unit.isPlayer() && this.commandAutoWarp && unit.isCommandable() && unit.command().targetPos != null) {
            CommandAI c = unit.command();
            boolean boosting = this.commandAutoWarpBoost && c.hasStance(UnitStance.boost);
            boolean payloadActing = this.commandAutoWarpPayload && (c.command == UnitCommand.loopPayloadCommand || c.command == UnitCommand.loadUnitsCommand || c.command == UnitCommand.loadBlocksCommand || c.command == UnitCommand.unloadPayloadCommand);
            boolean supportActing = this.commandAutoWarpSupport && (c.command == UnitCommand.mineCommand || c.command == UnitCommand.rebuildCommand || c.command == UnitCommand.assistCommand || c.command == UnitCommand.repairCommand);
            float d = Mathf.dst((float)unit.command().targetPos.getX(), (float)unit.command().targetPos.getY(), (float)unit.x, (float)unit.y);
            boolean shouldWarp = boosting && d > this.commandAutoWarpBoostDistance || payloadActing && d > this.commandAutoWarpPayloadDistance || supportActing && d > this.commandAutoWarpSupportDistance || d > this.commandAutoWarpDistance;
            UnitController unitController = unit.controller();
            if (unitController instanceof MinerAI) {
                MinerAI m = (MinerAI)unitController;
                if (m.ore != null) {
                    this.wx = m.ore.worldx();
                    this.wy = m.ore.worldy();
                    this.autoWarping = true;
                    return true;
                }
            }
            if (shouldWarp) {
                this.wx = unit.command().targetPos.getX();
                this.wy = unit.command().targetPos.getY();
                this.autoWarping = true;
                return true;
            }
        }
        return unit.isPlayer() && Core.input.keyDown(this.warpKey) && !Core.input.keyDown(this.warpBanKey) && !unit.isShooting() && this.warpCooldownTimer <= 0.0f;
    }

    public void update(Unit unit) {
        if (this.warpLockTimer > 0.0f) {
            this.warpLockTimer -= Time.delta;
            unit.x(this.warpLockX);
            unit.y(this.warpLockY);
            unit.lastX = this.warpLockX;
            unit.lastY = this.warpLockY;
            unit.vel.setZero();
        }
        if (this.commandAutoWarpBoost && !unit.type.stances.contains(UnitStance.boost)) {
            unit.type.stances.add(UnitStance.boost);
        }
        if (Vars.mobile && this.mobileAutoWarp && Core.settings.getBool("dushno-ve-mobile-auto-warp", false)) {
            this.mobileAutoWarpTimer = this.mobileCamXLast != Core.camera.position.x || this.mobileCamYLast != Core.camera.position.y ? 0.0f : (this.mobileAutoWarpTimer += Time.delta);
            this.mobileCamXLast = Core.camera.position.x;
            this.mobileCamYLast = Core.camera.position.y;
        }
        if (this.tryingWarp(unit)) {
            this.warpCharging = true;
            this.warpWarmup += Time.delta;
            if (!this.autoWarping && !Vars.headless) {
                this.wx = Mathf.clamp((float)Core.input.mouseWorldX(), (float)0.0f, (float)Vars.world.unitWidth());
                this.wy = Mathf.clamp((float)Core.input.mouseWorldY(), (float)0.0f, (float)Vars.world.unitHeight());
            }
            this.wRot = Mathf.atan2((float)(this.wx - unit.x), (float)(this.wy - unit.y)) * 57.295776f;
            if (Mathf.chanceDelta((double)this.warpPrepareEffectChance) && !Vars.headless) {
                this.warpPrepareEffect.at(unit.x + Mathf.range((float)this.warpPrepareEffectSpread), unit.y + Mathf.range((float)this.warpPrepareEffectSpread));
            }
            this.rotateToWarp(unit);
            if (this.warpStatus != StatusEffects.none) {
                unit.apply(this.warpStatus, 2.0f);
            }
            float d = Mathf.dst((float)unit.x, (float)unit.y, (float)this.wx, (float)this.wy);
            if (this.rotAllowWarp) {
                float f = this.warpMinWarmup * (d / this.warpMinWarmupDistance);
                float f2 = this.warpBaseWarmup > 0.0f ? this.warpBaseWarmup : 0.0f;
                if (this.warpWarmup >= f + f2) {
                    if (!Vars.net.active() || Vars.net.server()) {
                        this.warp(unit);
                    } else {
                        unit.x(this.wx);
                        unit.y(this.wy);
                        unit.lastX = this.wx;
                        unit.lastY = this.wy;
                        unit.vel.setZero();
                        WarpRequestPacket p = new WarpRequestPacket();
                        p.unitId = unit.id;
                        p.x = this.wx;
                        p.y = this.wy;
                        p.rot = this.wRot;
                        Vars.net.send((Object)p, false);
                        this.warpCooldownTimer = this.warpCooldown;
                        this.warpWarmup = 0.0f;
                        this.warpCharging = false;
                    }
                }
            }
        } else {
            this.warpWarmup = 0.0f;
            this.warpCharging = false;
        }
        if (this.warpCooldownTimer > 0.0f) {
            this.warpCooldownTimer -= Time.delta;
            this.warpCharging = false;
        }
    }

    public void warp(Unit unit) {
        this.warpCooldownTimer = this.warpCooldown;
        float x1 = unit.x;
        float y1 = unit.y;
        float x2 = this.wx;
        float y2 = this.wy;
        float r = this.wRot;
        float d = Mathf.dst((float)x1, (float)y1, (float)x2, (float)y2);
        if (!Vars.net.active() || Vars.net.server()) {
            CommandAI c;
            unit.x(x2);
            unit.y(y2);
            unit.lastX = x2;
            unit.lastY = y2;
            unit.vel.setZero();
            if (unit.isCommandable() && (c = unit.command()) != null && c.targetPos != null) {
                c.targetPos.set(x2, y2);
            }
            this.warpLockTimer = 30.0f;
            this.warpLockX = x2;
            this.warpLockY = y2;
        }
        if (Vars.headless) {
            WarpEffectPacket p = new WarpEffectPacket();
            p.x1 = x1;
            p.y1 = y1;
            p.x2 = x2;
            p.y2 = y2;
            p.rot = r;
            p.dist = d;
            p.unitId = unit.id;
            Vars.net.send((Object)p, false);
        } else {
            this.playWarpEffects(unit, x1, y1, x2, y2, r, d);
        }
    }

    private void playWarpEffects(final Unit unit, float x1, float y1, float x2, float y2, float r, final float d) {
        this.warpBeginEffect.at(x1, y1, r, this.warpEffectColor);
        this.warpEndEffect.at(x2, y2, r, this.warpEffectColor);
        Effect line = new Effect(this.warpTrailLife, 80000.0f, e -> {
            Drawf.light((float)x1, (float)y1, (float)x2, (float)y2, (float)(this.warpTrailStroke * e.fout()), (Color)this.warpEffectColor, (float)1.0f);
            Lines.stroke((float)(this.warpTrailStroke * e.fout()));
            Draw.color((Color)this.warpTrailColor1);
            Lines.line((float)x1, (float)y1, (float)x2, (float)y2);
            Lines.stroke((float)(this.warpTrailStroke * e.fout() * 0.6f));
            Draw.color((Color)this.warpTrailColor2);
            Lines.line((float)x1, (float)y1, (float)x2, (float)y2);
            Lines.stroke((float)(this.warpTrailStroke * e.fout() * 0.3f));
            Draw.color((Color)this.warpTrailColor3);
            Lines.line((float)x1, (float)y1, (float)x2, (float)y2);
        });
        line.at(x1, y1);
        if (this.useAutoWarpEffect) {
            WarpParticleEffect wp = new WarpParticleEffect(){
                {
                    this.generalLength = d;
                    this.lengthFrom = Math.min(20.0f, d / 36.0f);
                    this.lengthTo = Math.min(5.0f, d / 144.0f);
                    this.stroke = 2.0f;
                    this.colorFrom = WarpAbility.this.warpEffectColor;
                    this.colorTo = WarpAbility.this.warpEffectColor;
                    this.lifetime = 60.0f;
                    this.particles = Mathf.ceil((float)(d / 14.4f));
                    this.width = unit.hitSize() * 0.8f;
                }
            };
            wp.at(x1, y1, r);
        }
        this.warpSound.at(x1, y1, 1.0f, this.warpSoundVolume * Math.max(0.33f, d / this.warpMinWarmupDistance));
        this.warpSound.at(x2, y2, 1.0f, this.warpSoundVolume * Math.max(0.33f, d / this.warpMinWarmupDistance));
        Effect.shake((float)this.warpShake, (float)(this.warpShake * 2.0f), (float)x1, (float)y1);
        Effect.shake((float)this.warpShake, (float)(this.warpShake * 2.0f), (float)x2, (float)y2);
    }

    public void rotateToWarp(Unit unit) {
        this.rotAllowWarp = false;
        if (Angles.angleDist((float)this.wRot, (float)unit.rotation()) < unit.type.rotateSpeed * unit.speedMultiplier() * Time.delta) {
            unit.rotation(this.wRot);
            this.rotAllowWarp = true;
            return;
        }
        if (Mathf.sinDeg((float)(this.wRot - unit.rotation())) > 0.0f) {
            unit.rotation(unit.rotation() + unit.type.rotateSpeed * unit.speedMultiplier() * Time.delta);
        } else {
            unit.rotation(unit.rotation() - unit.type.rotateSpeed * unit.speedMultiplier() * Time.delta);
        }
    }

    public void draw(Unit unit) {
        if (this.warpCharging && !Vars.headless && this.warpEndParts.size > 0) {
            float prog = Mathf.clamp((float)(this.warpWarmup / this.warpMinWarmup));
            DrawPart.params.set(prog, prog, prog, prog, prog, prog, this.wx, this.wy, this.wRot);
            DrawPart.params.life = prog;
            for (DrawPart p : this.warpEndParts) {
                p.draw(DrawPart.params);
            }
        }
    }

    public static class WarpRequestPacket
    extends Packet {
        public int unitId;
        public float x;
        public float y;
        public float rot;

        public void write(Writes w) {
            w.i(this.unitId);
            w.f(this.x);
            w.f(this.y);
            w.f(this.rot);
        }

        public void read(Reads r) {
            this.unitId = r.i();
            this.x = r.f();
            this.y = r.f();
            this.rot = r.f();
        }

        public void handleServer(NetConnection con) {
            Unit u = (Unit)Groups.unit.getByID(this.unitId);
            if (u == null) {
                return;
            }
            if (con.player != null && u != con.player.unit()) {
                return;
            }
            if (con.player == null && !u.isPlayer()) {
                return;
            }
            WarpAbility ab = null;
            for (Ability a : u.abilities) {
                if (!(a instanceof WarpAbility)) continue;
                ab = (WarpAbility)a;
                break;
            }
            if (ab == null || ab.warpCooldownTimer > 0.0f) {
                return;
            }
            float d = Mathf.dst((float)u.x, (float)u.y, (float)this.x, (float)this.y);
            if (d > ab.warpMinWarmupDistance * 4.0f) {
                return;
            }
            float maxX = Vars.state.map.width * 8;
            float maxY = Vars.state.map.height * 8;
            if (this.x < 0.0f || this.y < 0.0f || this.x > maxX || this.y > maxY) {
                return;
            }
            ab.wx = this.x;
            ab.wy = this.y;
            ab.wRot = this.rot;
            ab.warp(u);
        }
    }

    public static class WarpEffectPacket
    extends Packet {
        public float x1;
        public float y1;
        public float x2;
        public float y2;
        public float rot;
        public float dist;
        public int unitId;

        public void write(Writes w) {
            w.f(this.x1);
            w.f(this.y1);
            w.f(this.x2);
            w.f(this.y2);
            w.f(this.rot);
            w.f(this.dist);
            w.i(this.unitId);
        }

        public void read(Reads r) {
            this.x1 = r.f();
            this.y1 = r.f();
            this.x2 = r.f();
            this.y2 = r.f();
            this.rot = r.f();
            this.dist = r.f();
            this.unitId = r.i();
        }

        public void handleClient() {
            Unit u = (Unit)Groups.unit.getByID(this.unitId);
            u.x(this.x2);
            u.y(this.y2);
            u.lastX = this.x2;
            u.lastY = this.y2;
            u.vel.setZero();
            WarpAbility ab = null;
            for (Ability a : u.abilities) {
                if (!(a instanceof WarpAbility)) continue;
                ab = (WarpAbility)a;
                break;
            }
            if (ab != null) {
                ab.playWarpEffects(u, this.x1, this.y1, this.x2, this.y2, this.rot, this.dist);
            }
        }
    }
}
