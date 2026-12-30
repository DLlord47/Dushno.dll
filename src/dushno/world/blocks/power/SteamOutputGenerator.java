package dushno.world.blocks.power;

import arc.math.Mathf;
import arc.util.Time;
import mindustry.gen.Building;
import mindustry.type.Liquid;
import mindustry.world.blocks.power.ConsumeGenerator;

/**
 * A ConsumeGenerator that additionally emits a small amount of steam directly to adjacent
 * accepting blocks (pipes, bridges, etc.) while running. If nothing accepts the steam, it is
 * simply not emitted (no overflow, no explosion).
 */
public class SteamOutputGenerator extends ConsumeGenerator{
    /** Liquid emitted to neighbours (steam). */
    public Liquid steam;
    /** Steam emitted per tick at full efficiency. */
    public float steamOutput = 0f;
    /** If true, power/outputs ramp up with warmup like the vanilla impact reactor: efficiency * warmup^warmupExponent. */
    public boolean scaleWithWarmup = false;
    public float warmupExponent = 5f;

    public SteamOutputGenerator(String name){
        super(name);
    }

    public class SteamGeneratorBuild extends ConsumeGeneratorBuild{
        public float totalProgress;

        @Override
        public float totalProgress(){
            return totalProgress;
        }

        @Override
        public void updateTile(){
            if(scaleWithWarmup){
                // same warmup progression as ConsumeGenerator.updateTile, used to scale efficiency before it runs
                float targetWarm = Mathf.lerpDelta(warmup, efficiency > 0f ? 1f : 0f, warmupSpeed);
                efficiencyMultiplier = Mathf.pow(Mathf.clamp(targetWarm), warmupExponent);
            }
            super.updateTile();
            totalProgress += warmup * Time.delta;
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
    }
}
