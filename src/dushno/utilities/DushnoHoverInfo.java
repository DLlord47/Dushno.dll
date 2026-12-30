package dushno.utilities;

import arc.Core;
import arc.scene.Element;
import arc.scene.ui.layout.Table;
import mindustry.Vars;
import mindustry.ui.fragments.PlacementFragment;
import mindustry.world.Block;

import dushno.world.blocks.production.MultiCrafter;

import java.lang.reflect.Field;

/**
 * Adds a recipe list to the vanilla block info panel above the build menu (PlacementFragment#topTable)
 * when the hovered/selected block in the menu is a {@link MultiCrafter}.
 * Placed buildings show their current recipe via {@code MultiCrafterBuild.display}.
 */
public class DushnoHoverInfo{
    private static Field topTableField, menuHoverField;
    private static boolean inited;

    /** Marker subclass so the vanilla top table can be checked for an already added recipe panel. */
    private static class RecipePanel extends Table{
        final Block block;

        RecipePanel(Block block){
            this.block = block;
        }
    }

    private static void init(){
        inited = true;
        try{
            topTableField = PlacementFragment.class.getDeclaredField("topTable");
            topTableField.setAccessible(true);
            menuHoverField = PlacementFragment.class.getDeclaredField("menuHoverBlock");
            menuHoverField.setAccessible(true);
        }catch(Throwable t){
            topTableField = null;
            menuHoverField = null;
        }
    }

    public static void update(){
        if(Vars.headless) return;
        if(!inited) init();
        if(topTableField == null || menuHoverField == null) return;
        if(Vars.ui == null || Vars.ui.hudfrag == null || Vars.ui.hudfrag.blockfrag == null) return;
        if(Vars.control == null || Vars.control.input == null) return;

        PlacementFragment pf = Vars.ui.hudfrag.blockfrag;
        try{
            // PlacementFragment.topTable is the outer frame; vanilla clears/reuses its first child Table
            // (the one with the update listener) whenever the displayed block changes. Our panel must be
            // added to that inner table, otherwise it would stay forever and show up for every block.
            Table top = (Table)topTableField.get(pf);
            if(top == null) return;
            Table content = null;
            for(Element child : top.getChildren()){
                if(child instanceof Table && !(child instanceof RecipePanel)){
                    content = (Table)child;
                    break;
                }
            }
            if(content == null) return;

            Block menuHover = (Block)menuHoverField.get(pf);
            Block selected = Vars.control.input.block;
            Block display = menuHover != null ? menuHover : selected;
            if(!(display instanceof MultiCrafter)) return;

            // Do not duplicate our part while the same content rebuild is pending.
            for(Element child : content.getChildren()){
                if(child instanceof RecipePanel) return;
            }
            if(content.getChildren().size == 0) return;

            MultiCrafter mc = (MultiCrafter)display;
            if(mc.recipes.size == 0) return;

            Table panel = new RecipePanel(display);
            panel.left().marginTop(2f);
            panel.add("[lightgray]" + Core.bundle.get("stat.dushno-recipes") + ":[]").left().padBottom(2f).row();
            panel.add(MultiCrafter.buildRecipeTable(mc.recipes, -1, 16f, true)).left();
            content.row();
            content.add(panel).growX().left().padTop(2f);
        }catch(Throwable ignored){
        }
    }
}
