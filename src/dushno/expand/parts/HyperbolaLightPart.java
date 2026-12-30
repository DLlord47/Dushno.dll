package dushno.expand.parts;


import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Nullable;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.part.DrawPart;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;

public class HyperbolaLightPart
extends DrawPart {
    public float a = 8.0f;
    public float b = 16.0f;
    public float drawInterval = 8.0f;
    public int times = 20;
    public float offset = 0.001f;
    public float opacity = 1.0f;
    public float opacityPow = 2.0f;
    public Color color = Pal.power;
    @Nullable
    public Color colorTo;
    public boolean useProgress = false;
    public DrawPart.PartProgress progress = DrawPart.PartProgress.warmup;
    public DrawPart.PartProgress colorProgress = DrawPart.PartProgress.warmup;
    public float x;
    public float y;
    public float rotation;
    public boolean extra = false;
    public float extraDrawIntervalMultiplier = 0.25f;
    public float extraAlpha = 0.4f;
    public float extraAlphaPow = 4.0f;
    public float extraSizeMultiplier = 1.4f;
    public boolean shrink = true;
    public boolean mirror = false;
    public boolean parabola = false;
    public float c = 8.0f;
    public boolean linear = false;
    public float d = 0.05f;
    public boolean settingOnly = false;
    public TextureRegion circleSoft = new TextureRegion();

    public void load(String name) {
        if (Vars.headless) {
            return;
        }
        this.circleSoft = Core.atlas.find("dushno-circle-soft");
    }

    public void draw(DrawPart.PartParams params) {
        float prog;
        if (Vars.headless || !Vars.state.rules.lighting && !Vars.state.isCampaign() || this.settingOnly && !Core.settings.getBool("dushno-ve-core-unit-light", true)) {
            return;
        }
        float f = prog = this.useProgress ? this.progress.getClamp(params, true) : 1.0f;
        if (prog <= 0.0f) {
            return;
        }
        float colProg = this.colorTo == null ? 0.0f : this.colorProgress.getClamp(params, true);
        Color col = this.colorTo == null ? this.color : this.color.cpy().lerp(this.colorTo, colProg);
        int t = Mathf.ceil((float)((float)this.times * prog));
        float z = Draw.z();
        Draw.z((float)140.0f);
        Tmp.v1.set(this.x, this.y).rotate(params.rotation - 90.0f);
        float px = params.x + Tmp.v1.x;
        float py = params.y + Tmp.v1.y;
        Draw.blend((Blending)Blending.additive);
        Draw.color((Color)col);
        if (!this.parabola && !this.linear) {
            float b = this.shrink ? Math.max(this.b * prog, this.offset) : this.b;
            for (int i = 0; i < t; ++i) {
                float resultR;
                float resultD;
                double x = (float)i * this.drawInterval + this.a + this.offset;
                double a2 = this.a * this.a;
                double x2 = x * x;
                double tmp1 = Math.sqrt(x2 / a2 - 1.0);
                double tmp2 = 2.0 / a2;
                double y = (double)b * tmp1;
                double dy = (double)b * tmp2 * x / tmp1;
                double d2y = (double)b * tmp2 * (1.0 / tmp1 - 0.5 * tmp2 * x2 / (tmp1 * (x2 / a2 - 1.0)));
                double tmp3 = 1.0 + dy * dy;
                double R = tmp3 * Math.sqrt(tmp3) / Math.abs(d2y);
                double xR = x + Math.sqrt(R * R - y * y);
                double xr = x + y / dy;
                double r = y * Math.sqrt(1.0 / (dy * dy) + 1.0);
                float resultO = prog * this.opacity * Mathf.pow((float)((float)(t - i) / (float)t), (float)this.opacityPow);
                if (Double.isNaN(r) || r > R) {
                    resultD = (float)xR;
                    resultR = (float)R;
                } else {
                    resultD = (float)xr;
                    resultR = (float)r;
                }
                Drawf.light((float)(px + resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)resultR, (Color)col, (float)resultO);
                if (this.mirror) {
                    Drawf.light((float)(px - resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)resultR, (Color)col, (float)resultO);
                }
                if (!this.extra || this.extraDrawIntervalMultiplier != 1.0f) continue;
                Draw.alpha((float)(prog * this.extraAlpha * Mathf.pow((float)((float)(t - i) / (float)t), (float)this.extraAlphaPow)));
                Draw.rect((TextureRegion)this.circleSoft, (float)(px + resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
                if (!this.mirror) continue;
                Draw.rect((TextureRegion)this.circleSoft, (float)(px - resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
            }
            if (this.extra && this.extraDrawIntervalMultiplier != 1.0f) {
                int te = Mathf.ceil((float)((float)this.times * prog / this.extraDrawIntervalMultiplier));
                for (int i = 0; i < te; ++i) {
                    float resultR;
                    float resultD;
                    double x = (float)i * this.drawInterval * this.extraDrawIntervalMultiplier + this.a + this.offset;
                    double a2 = this.a * this.a;
                    double x2 = x * x;
                    double tmp1 = Math.sqrt(x2 / a2 - 1.0);
                    double tmp2 = 2.0 / a2;
                    double y = (double)b * tmp1;
                    double dy = (double)b * tmp2 * x / tmp1;
                    double d2y = (double)b * tmp2 * (1.0 / tmp1 + tmp2 * x2 / (tmp1 * (x2 / a2 - 1.0)));
                    double tmp3 = 1.0 + dy * dy;
                    double R = tmp3 * Math.sqrt(tmp3) / Math.abs(d2y);
                    double xR = x + Math.sqrt(R * R - y * y);
                    double xr = x + y / dy;
                    double r = y * Math.sqrt(1.0 / (dy * dy) + 1.0);
                    if (Double.isNaN(r) || r > R) {
                        resultD = (float)xR;
                        resultR = (float)R;
                    } else {
                        resultD = (float)xr;
                        resultR = (float)r;
                    }
                    Draw.alpha((float)(prog * this.extraAlpha * Mathf.pow((float)((float)(te - i) / (float)te), (float)this.extraAlphaPow)));
                    Draw.rect((TextureRegion)this.circleSoft, (float)(px + resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
                    if (!this.mirror) continue;
                    Draw.rect((TextureRegion)this.circleSoft, (float)(px - resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
                }
            }
        } else if (!this.linear) {
            float c = this.shrink ? Math.max(this.c * prog, this.offset) : this.c;
            for (int i = 0; i < t; ++i) {
                float resultR;
                float resultD;
                double tmp1;
                double x = (float)i * this.drawInterval + this.offset;
                double y = tmp1 = Math.sqrt((double)c * x);
                double dy = (double)c / tmp1;
                double d2y = (double)(-0.5f * c * c) / ((double)c * x * tmp1);
                double tmp3 = 1.0 + dy * dy;
                double R = tmp3 * Math.sqrt(tmp3) / Math.abs(d2y);
                double xR = x + Math.sqrt(R * R - y * y);
                double xr = x + y / dy;
                double r = y * Math.sqrt(1.0 / (dy * dy) + 1.0);
                float resultO = prog * this.opacity * Mathf.pow((float)((float)(t - i) / (float)t), (float)this.opacityPow);
                if (Double.isNaN(r) || r > R) {
                    resultD = (float)xR;
                    resultR = (float)R;
                } else {
                    resultD = (float)xr;
                    resultR = (float)r;
                }
                Drawf.light((float)(px + resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)resultR, (Color)col, (float)resultO);
                if (this.mirror) {
                    Drawf.light((float)(px - resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)resultR, (Color)col, (float)resultO);
                }
                if (!this.extra || this.extraDrawIntervalMultiplier != 1.0f) continue;
                Draw.alpha((float)(prog * this.extraAlpha * Mathf.pow((float)((float)(t - i) / (float)t), (float)this.extraAlphaPow)));
                Draw.rect((TextureRegion)this.circleSoft, (float)(px + resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
                if (!this.mirror) continue;
                Draw.rect((TextureRegion)this.circleSoft, (float)(px - resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
            }
            if (this.extra && this.extraDrawIntervalMultiplier != 1.0f) {
                int te = Mathf.ceil((float)((float)this.times * prog / this.extraDrawIntervalMultiplier));
                for (int i = 0; i < te; ++i) {
                    float resultR;
                    float resultD;
                    double tmp1;
                    double x = (float)i * this.drawInterval * this.extraDrawIntervalMultiplier + this.offset;
                    double y = tmp1 = Math.sqrt((double)c * x);
                    double dy = (double)c / tmp1;
                    double d2y = (double)(-0.5f * c * c) / ((double)c * x * tmp1);
                    double tmp3 = 1.0 + dy * dy;
                    double R = tmp3 * Math.sqrt(tmp3) / Math.abs(d2y);
                    double xR = x + Math.sqrt(R * R - y * y);
                    double xr = x + y / dy;
                    double r = y * Math.sqrt(1.0 / (dy * dy) + 1.0);
                    if (Double.isNaN(r) || r > R) {
                        resultD = (float)xR;
                        resultR = (float)R;
                    } else {
                        resultD = (float)xr;
                        resultR = (float)r;
                    }
                    Draw.alpha((float)(prog * this.extraAlpha * Mathf.pow((float)((float)(te - i) / (float)te), (float)this.extraAlphaPow)));
                    Draw.rect((TextureRegion)this.circleSoft, (float)(px + resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
                    if (!this.mirror) continue;
                    Draw.rect((TextureRegion)this.circleSoft, (float)(px - resultD * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - resultD * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(resultR * this.extraSizeMultiplier), (float)(resultR * this.extraSizeMultiplier));
                }
            }
        } else {
            for (int i = 0; i < t; ++i) {
                float x = (float)i * this.drawInterval;
                float r = (x * this.d + this.c) * prog;
                float resultO = prog * this.opacity * Mathf.pow((float)((float)(t - i) / (float)t), (float)this.opacityPow);
                Drawf.light((float)(px + x * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + x * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)r, (Color)col, (float)resultO);
                if (this.mirror) {
                    Drawf.light((float)(px - x * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - x * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)r, (Color)col, (float)resultO);
                }
                if (!this.extra || this.extraDrawIntervalMultiplier != 1.0f) continue;
                Draw.alpha((float)(prog * this.extraAlpha * Mathf.pow((float)((float)(t - i) / (float)t), (float)this.extraAlphaPow)));
                Draw.rect((TextureRegion)this.circleSoft, (float)(px + x * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + x * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(r * this.extraSizeMultiplier), (float)(r * this.extraSizeMultiplier));
                if (!this.mirror) continue;
                Draw.rect((TextureRegion)this.circleSoft, (float)(px - x * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - x * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(r * this.extraSizeMultiplier), (float)(r * this.extraSizeMultiplier));
            }
            if (this.extra && this.extraDrawIntervalMultiplier != 1.0f) {
                int te = Mathf.ceil((float)((float)this.times * prog / this.extraDrawIntervalMultiplier));
                for (int i = 0; i < te; ++i) {
                    float x = (float)i * this.drawInterval * this.extraDrawIntervalMultiplier;
                    float r = (x * this.d + this.c) * prog;
                    Draw.alpha((float)(prog * this.extraAlpha * Mathf.pow((float)((float)(te - i) / (float)te), (float)this.extraAlphaPow)));
                    Draw.rect((TextureRegion)this.circleSoft, (float)(px + x * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py + x * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(r * this.extraSizeMultiplier), (float)(r * this.extraSizeMultiplier));
                    if (!this.mirror) continue;
                    Draw.rect((TextureRegion)this.circleSoft, (float)(px - x * Mathf.cosDeg((float)(params.rotation + this.rotation))), (float)(py - x * Mathf.sinDeg((float)(params.rotation + this.rotation))), (float)(r * this.extraSizeMultiplier), (float)(r * this.extraSizeMultiplier));
                }
            }
        }
        Draw.z((float)z);
        Draw.blend();
        Draw.color();
    }
}
