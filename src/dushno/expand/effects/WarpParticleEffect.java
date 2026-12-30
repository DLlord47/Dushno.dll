package dushno.expand.effects;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import mindustry.entities.Effect;
import mindustry.graphics.Drawf;

public class WarpParticleEffect
extends Effect {
    private static final Rand rand = new Rand();
    private static final Vec2 rv = new Vec2();
    public float width = 24.0f;
    public float generalLength = 720.0f;
    public float stroke = 1.0f;
    public float lengthFrom = 20.0f;
    public float lengthTo = 5.0f;
    public int particles = 50;
    public Color colorFrom = Color.valueOf((String)"00ffce").mul(1.2f);
    public Color colorTo = Color.valueOf((String)"00ffce");
    public Interp interp = Interp.circleOut;
    public Interp sizeInterp = Interp.pow2In;
    public Interp colorInterp = Interp.linear;
    public float cone = 0.0f;

    public WarpParticleEffect() {
        this.clip = this.generalLength * 2.0f;
    }

    public void render(Effect.EffectContainer e) {
        float rawfin = e.fin();
        float fin = e.fin(this.interp);
        float colFin = e.fin(this.colorInterp);
        Draw.color((Color)this.colorFrom, (Color)this.colorTo, (float)colFin);
        Lines.stroke((float)this.sizeInterp.apply(this.stroke, 0.0f, rawfin));
        float len = this.sizeInterp.apply(this.lengthFrom, this.lengthTo, rawfin);
        rand.setSeed((long)e.id);
        for (int i = 0; i < this.particles; ++i) {
            float l = this.generalLength * fin;
            float c = rand.random(-1.0f, 1.0f);
            float lm = rand.random(0.5f, 2.0f);
            rv.trns(e.rotation + rand.range(this.cone), rand.random(l) * Mathf.pow((float)Mathf.clamp((float)(1.0f - Math.abs(c))), (float)0.5f));
            float x = WarpParticleEffect.rv.x + this.width * 0.5f * c * Mathf.cosDeg((float)(e.rotation - 90.0f));
            float y = WarpParticleEffect.rv.y + this.width * 0.5f * c * Mathf.sinDeg((float)(e.rotation - 90.0f));
            Lines.lineAngle((float)(e.x + x), (float)(e.y + y), (float)e.rotation, (float)(Mathf.clamp((float)(e.fout() - (1.0f - lm))) * len * Mathf.pow((float)Mathf.clamp((float)(1.25f - Math.abs(c))), (float)0.5f)), (float)0.0f);
            Drawf.light((float)(e.x + x), (float)(e.y + y), (float)len, (Color)Draw.getColor(), (float)1.0f);
        }
    }
}
