package dushno.world.draw;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

/**
 * Warmup-gated effect layer / animated sequence.
 * Draws block.name + prefix (or prefix + 0..frames-1) only while the building is working
 * (warmup > minWarmup), with alpha scaled by warmup. Can spin, use several frames and additive blending.
 */
public class DrawAnimatedFrames extends DrawBlock{
    public String prefix = "";
    public int frames = 1;
    public float frameDuration = 6f;
    public Color color = Color.white;
    public float alpha = 1f;
    public float minWarmup = 0.02f;
    public boolean additive = true;
    public boolean spin = false;
    public float rotateSpeed = 0f;
    /** If true, rotation phase follows the building's work progress, so spinning accelerates with warmup. */
    public boolean warmupSpin = false;
    /** If true, rotation speed is proportional to the building's power output (productionEfficiency). */
    public boolean efficiencySpin = false;
    /** If true, the layer is always visible (ignores warmup), e.g. mechanical rotating parts. */
    public boolean alwaysActive = false;
    /** If true, consecutive frames crossfade smoothly: next frame appears first, then the previous fades out. */
    public boolean fadeFrames = false;
    public TextureRegion[] regions;
    private final arc.struct.ObjectFloatMap<Integer> spinPhase = new arc.struct.ObjectFloatMap<>();

    public DrawAnimatedFrames(){
    }

    public DrawAnimatedFrames(String prefix, int frames, float frameDuration, Color color){
        this.prefix = prefix;
        this.frames = frames;
        this.frameDuration = frameDuration;
        this.color = color;
    }

    @Override
    public void load(Block block){
        regions = new TextureRegion[frames];
        for(int i = 0; i < frames; i++){
            regions[i] = Core.atlas.find(block.name + prefix + (frames > 1 ? i : ""));
        }
    }

    @Override
    public TextureRegion[] icons(Block block){
        // effect layers are not part of the block UI icon
        return new TextureRegion[0];
    }

    @Override
    public void draw(Building build){
        if(regions == null || regions.length == 0) return;
        float w = alwaysActive ? 1f : build.warmup();
        if(w <= minWarmup) return;
        float angle;
        if(efficiencySpin){
            float eff = 0f;
            if(build instanceof mindustry.world.blocks.power.PowerGenerator.GeneratorBuild){
                eff = ((mindustry.world.blocks.power.PowerGenerator.GeneratorBuild)build).productionEfficiency;
            }else{
                // Use the real warmup (not the alwaysActive visibility override), so idle blocks stop rotating.
                eff = build.warmup();
            }
            int key = build.tile != null ? build.tile.pos() : 0;
            float cur = spinPhase.get(key, 0f) + Time.delta * rotateSpeed * eff;
            if(spinPhase.size > 4096) spinPhase.clear();
            spinPhase.put(key, cur);
            angle = cur;
        }else{
            float phase = Time.time;
            if(warmupSpin){
                if(build instanceof mindustry.world.blocks.power.ConsumeGenerator.ConsumeGeneratorBuild){
                    phase = ((mindustry.world.blocks.power.ConsumeGenerator.ConsumeGeneratorBuild)build).totalTime;
                }else if(build instanceof mindustry.world.blocks.production.GenericCrafter.GenericCrafterBuild){
                    phase = ((mindustry.world.blocks.production.GenericCrafter.GenericCrafterBuild)build).totalProgress;
                }
            }
            angle = phase * rotateSpeed;
        }
        if(fadeFrames && regions.length > 1){
            float t = Time.time / frameDuration;
            int i0 = (int)t % regions.length;
            int i1 = (i0 + 1) % regions.length;
            float f = t - (float)Math.floor(t);
            // next frame starts appearing immediately; previous frame starts fading out later
            float nextA = Mathf.clamp(f * 1.6f, 0f, 1f);
            float curA = Mathf.clamp((1f - f) * 1.6f, 0f, 1f);
            TextureRegion r0 = regions[i0], r1 = regions[i1];
            if(additive) Draw.blend(Blending.additive);
            if(r0 != null && r0.found()){
                Draw.color(color, alpha * w * curA);
                if(spin) Draw.rect(r0, build.x, build.y, angle);
                else Draw.rect(r0, build.x, build.y);
            }
            if(r1 != null && r1.found()){
                Draw.color(color, alpha * w * nextA);
                if(spin) Draw.rect(r1, build.x, build.y, angle);
                else Draw.rect(r1, build.x, build.y);
            }
            if(additive) Draw.blend();
            Draw.color();
            return;
        }
        TextureRegion reg = regions[frames > 1 ? (int)(Time.time / frameDuration) % regions.length : 0];
        if(reg == null || !reg.found()) return;
        if(additive) Draw.blend(Blending.additive);
        Draw.color(color, alpha * w);
        if(spin){
            Draw.rect(reg, build.x, build.y, angle);
        }else{
            Draw.rect(reg, build.x, build.y);
        }
        if(additive) Draw.blend();
        Draw.color();
    }
}
