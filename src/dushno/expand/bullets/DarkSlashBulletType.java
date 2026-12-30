package dushno.expand.bullets;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.RailBulletType;
import mindustry.entities.effect.WrapEffect;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;

public class DarkSlashBulletType
extends BasicBulletType {
    public float slashLength = 64.0f;
    public float slashWidth = 8.0f;
    public float slashStroke = 2.0f;
    public boolean slashHorizontallyShrink = true;
    public float slashAngleOffset = 90.0f;
    public float slashAngleRand = 90.0f;
    public float slashDamageInterval = 5.0f;
    public RailBulletType damageDealer = new RailBulletType(){
        {
            this.hitEffect = this.despawnEffect = Fx.none;
            this.pierceDamageFactor = 0.0f;
            this.pierceCap = -1;
        }
    };

    public DarkSlashBulletType() {
        this.absorbable = false;
        this.reflectable = false;
        this.hittable = false;
        this.collides = false;
        this.hitEffect = this.despawnEffect = Fx.none;
        this.speed = 0.0f;
        this.lifetime = 30.0f;
    }

    public void init(Bullet b) {
        super.init(b);
        b.rotation(b.rotation() + this.slashAngleOffset + Mathf.range((float)(this.slashAngleRand / 2.0f)));
        this.intervalRandomSpread = 0.0f;
        this.intervalSpread = 180.0f;
        this.bulletInterval = this.slashDamageInterval;
        this.intervalBullets = 2;
        this.intervalBullet = this.damageDealer;
        this.damageDealer.damage = this.damage;
        this.damageDealer.hitColor = this.frontColor;
        this.damageDealer.length = this.slashLength;
        this.damageDealer.status = this.status;
        this.damageDealer.statusDuration = this.statusDuration;
        this.damageDealer.statusChance = this.statusChance;
        this.damageDealer.knockback = this.knockback;
        this.damageDealer.buildingDamageMultiplier = this.buildingDamageMultiplier;
        this.damageDealer.armorMultiplier = this.armorMultiplier;
        this.damageDealer.pierceArmor = this.pierceArmor;
        this.damageDealer.blockArmorMultiplier = this.blockArmorMultiplier;
        this.damageDealer.pierceEffect = new WrapEffect(){
            {
                this.effect = Fx.hitLaserBlast;
                this.color = DarkSlashBulletType.this.backColor;
            }
        };
    }

    public void draw(Bullet b) {
        Draw.z((float)99.99f);
        Draw.color((Color)this.frontColor.cpy().lerp(this.backColor, b.fin()));
        float stroke = this.slashStroke * (1.0f - b.fin());
        Lines.stroke((float)stroke);
        float pLen = this.slashHorizontallyShrink ? 1.0f : 1.0f - b.fin();
        float pWid = this.slashHorizontallyShrink ? 1.0f - b.fin() : 1.0f;
        float len = this.slashLength * 0.5f;
        float wid = this.slashWidth * 0.5f;
        float r = b.rotation();
        float x1 = b.x + pLen * len * Mathf.cosDeg((float)r);
        float y1 = b.y + pLen * len * Mathf.sinDeg((float)r);
        float x2 = b.x + pWid * wid * Mathf.cosDeg((float)(r - 90.0f));
        float y2 = b.y + pWid * wid * Mathf.sinDeg((float)(r - 90.0f));
        float x3 = b.x - pLen * len * Mathf.cosDeg((float)r);
        float y3 = b.y - pLen * len * Mathf.sinDeg((float)r);
        float x4 = b.x - pWid * wid * Mathf.cosDeg((float)(r - 90.0f));
        float y4 = b.y - pWid * wid * Mathf.sinDeg((float)(r - 90.0f));
        Lines.quad((float)x1, (float)y1, (float)x2, (float)y2, (float)x3, (float)y3, (float)x4, (float)y4);
        Drawf.light((float)x1, (float)y1, (float)x2, (float)y2, (float)stroke, (Color)this.frontColor, (float)1.0f);
        Drawf.light((float)x2, (float)y2, (float)x3, (float)y3, (float)stroke, (Color)this.frontColor, (float)1.0f);
        Drawf.light((float)x3, (float)y3, (float)x4, (float)y4, (float)stroke, (Color)this.frontColor, (float)1.0f);
        Drawf.light((float)x4, (float)y4, (float)x1, (float)y1, (float)stroke, (Color)this.frontColor, (float)1.0f);
        Draw.z((float)99.9f);
        Draw.color((Color)Color.black);
        Fill.quad((float)x1, (float)y1, (float)x2, (float)y2, (float)x3, (float)y3, (float)x4, (float)y4);
        Draw.color();
    }
}
