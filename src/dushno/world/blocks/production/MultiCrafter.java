package dushno.world.blocks.production;

import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Nullable;
import arc.util.Scaling;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.gen.Unit;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.ui.Styles;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatValue;

/**
 * A crafter that can switch between several recipes (right-click config menu).
 * Power consumption, item capacity and drawers are shared; inputs, outputs and craft time are per recipe.
 */
public class MultiCrafter extends GenericCrafter{
    public static final Stat recipesStat = new Stat("dushno-recipes");
    public Seq<Recipe> recipes = new Seq<>();

    public MultiCrafter(String name){
        super(name);
        configurable = true;
        saveConfig = true;
        hasItems = true;
    }

    public static class Recipe{
        public final ItemStack[] inputs;
        public final ItemStack[] outputs;
        public final float craftTime;

        public Recipe(ItemStack[] inputs, ItemStack[] outputs, float craftTime){
            this.inputs = inputs;
            this.outputs = outputs;
            this.craftTime = craftTime;
        }
    }

    public Recipe addRecipe(ItemStack[] inputs, ItemStack[] outputs, float craftTime){
        Recipe r = new Recipe(inputs, outputs, craftTime);
        recipes.add(r);
        return r;
    }

    @Override
    public void setStats(){
        super.setStats();
        if(recipes.size > 0){
            stats.add(recipesStat, (StatValue)table -> table.add(buildRecipeTable(recipes, -1, 20f, true)).left());
        }
    }

    /** Builds a compact recipe list; if currentIndex >= 0 the selected recipe is highlighted with an arrow. */
    public static Table buildRecipeTable(Seq<Recipe> recipes, int currentIndex, float iconSize, boolean showTime){
        Table table = new Table();
        table.left();
        for(int i = 0; i < recipes.size; i++){
            Recipe r = recipes.get(i);
            int idx = i;
            boolean cur = currentIndex >= 0 && i == currentIndex;
            if(i > 0) table.row();
            table.table(line -> {
                line.left();
                if(currentIndex >= 0){
                    line.add((cur ? "> " : "   ") + (idx + 1) + ". ").color(cur ? Color.valueOf("ffd37f") : Color.lightGray).padRight(2f);
                }else if(recipes.size > 1){
                    line.add((idx + 1) + ". ").color(Color.lightGray).padRight(2f);
                }
                for(ItemStack in : r.inputs){
                    line.image(in.item.uiIcon).size(iconSize).scaling(Scaling.fit).padRight(1f);
                    line.add("" + in.amount).color(Color.lightGray).padRight(4f);
                }
                line.add("->").color(Color.lightGray).padRight(4f);
                for(ItemStack out : r.outputs){
                    line.image(out.item.uiIcon).size(iconSize).scaling(Scaling.fit).padRight(1f);
                    line.add("" + out.amount).color(Color.white).padRight(4f);
                }
                if(showTime){
                    line.add(Strings.autoFixed(r.craftTime / 60f, 1) + "s").color(Color.gray);
                }
            }).left();
        }
        return table;
    }

    public class MultiCrafterBuild extends GenericCrafterBuild{
        public int recipeIndex = 0;

        public Recipe recipe(){
            return recipes.size == 0 ? null : recipes.get(Mathf.clamp(recipeIndex, 0, recipes.size - 1));
        }

        public int needAmount(@Nullable Recipe r, Item item){
            if(r == null) return 0;
            for(ItemStack st : r.inputs){
                if(st.item == item) return st.amount;
            }
            return 0;
        }

        public boolean hasOutputSpace(Recipe r){
            for(ItemStack out : r.outputs){
                if(items.get(out.item) + out.amount > itemCapacity) return false;
            }
            return true;
        }

        @Override
        public int getMaximumAccepted(Item item){
            int need = needAmount(recipe(), item);
            return need <= 0 ? 0 : Math.min(need, itemCapacity);
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            int need = needAmount(recipe(), item);
            return need > 0 && items.get(item) < Math.min(need, itemCapacity);
        }

        @Override
        public boolean shouldConsume(){
            Recipe r = recipe();
            return enabled && r != null && items.has(r.inputs) && hasOutputSpace(r);
        }

        protected void craftRecipe(Recipe r){
            items.remove(r.inputs);
            for(ItemStack out : r.outputs){
                items.add(out.item, out.amount);
            }
            if(wasVisible){
                craftEffect.at(x, y);
            }
        }

        @Override
        public void updateTile(){
            Recipe r = recipe();
            if(r == null){
                warmup = Mathf.approachDelta(warmup, 0f, warmupSpeed);
                totalProgress += warmup * Time.delta;
                return;
            }
            boolean ready = efficiency > 0f && items.has(r.inputs) && hasOutputSpace(r);
            if(ready){
                progress += edelta() / r.craftTime;
                warmup = Mathf.approachDelta(warmup, 1f, warmupSpeed);
                if(wasVisible && Mathf.chanceDelta(updateEffectChance)){
                    updateEffect.at(x + Mathf.range(size * updateEffectSpread), y + Mathf.range(size * updateEffectSpread));
                }
            }else{
                warmup = Mathf.approachDelta(warmup, 0f, warmupSpeed);
            }
            totalProgress += warmup * Time.delta;

            if(progress >= 1f){
                if(efficiency > 0f && items.has(r.inputs) && hasOutputSpace(r)){
                    progress -= 1f;
                    craftRecipe(r);
                }else{
                    progress = 1f;
                }
            }

            // Push outputs (and leftovers of a previous recipe) to adjacent blocks.
            if(timer(timerDump, dumpTime / timeScale)){
                for(int i = 0; i < items.length(); i++){
                    Item item = Vars.content.item(i);
                    if(item == null || items.get(i) <= 0 || needAmount(r, item) > 0) continue;
                    int amount = Math.min(items.get(i), 8);
                    for(int j = 0; j < amount; j++){
                        if(!dump(item)) break;
                    }
                }
            }
        }

        @Override
        public void display(Table table){
            super.display(table);
            Recipe r = recipe();
            if(r == null) return;
            table.row();
            table.table(t -> {
                t.left();
                t.add("[lightgray]" + Core.bundle.get("dushno-recipe-current") + ":[] ").padRight(4f);
                for(ItemStack out : r.outputs){
                    t.image(out.item.uiIcon).size(16f).scaling(Scaling.fit).padRight(2f);
                    t.add(out.amount + " " + out.item.localizedName).color(Color.white).padRight(6f);
                }
            }).growX().left().padTop(4f);
            table.row();
            table.add(buildRecipeTable(recipes, recipeIndex, 16f, true)).left().padTop(2f);
        }

        @Override
        public Object config(){
            return recipeIndex;
        }

        @Override
        public void configured(@Nullable Unit builder, @Nullable Object value){
            if(value instanceof Number){
                int idx = ((Number)value).intValue();
                if(idx >= 0 && idx < recipes.size && idx != recipeIndex){
                    recipeIndex = idx;
                    progress = 0f;
                }
            }
            super.configured(builder, value);
        }

        @Override
        public void buildConfiguration(Table table){
            table.clearChildren();
            for(int i = 0; i < recipes.size; i++){
                int idx = i;
                Recipe r = recipes.get(i);
                String label = r.outputs.length > 0 ? r.outputs[0].item.localizedName : "#" + (i + 1);
                if(r.outputs.length > 0){
                    table.button(label, new TextureRegionDrawable(r.outputs[0].item.uiIcon), Styles.togglet, () -> configure(idx)).size(190f, 44f).pad(3f).row();
                }else{
                    table.button(label, Styles.togglet, () -> configure(idx)).size(190f, 44f).pad(3f).row();
                }
            }
        }

        @Override
        public byte version(){
            return 1;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(recipeIndex);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 1){
                int idx = read.i();
                recipeIndex = recipes.size == 0 ? 0 : Mathf.clamp(idx, 0, recipes.size - 1);
            }else{
                recipeIndex = 0;
            }
        }
    }
}
