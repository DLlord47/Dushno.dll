package dushno;

import arc.*;
import arc.util.*;
import mindustry.game.EventType.*;
import mindustry.mod.*;

import dushno.content.*;
import dushno.utilities.*;

public class Dushno extends Mod{
    public static final String tag = "[Dushno.dll]";
    long last = -1;

    public Dushno(){
        Log.infoTag(tag, "Initializing...");

        Events.on(ContentInitEvent.class, e -> DushnoOverrides.apply());
        Events.on(ClientLoadEvent.class, e -> DushnoSettings.create());
        DushnoRadiation.register();
        Events.run(Trigger.update, DushnoRadiation::update);
        Events.run(Trigger.update, DushnoHoverInfo::update);
    }

    @Override
    public void loadContent(){
        logTime("Loading content...");

        DushnoItems.load();
        logTime("Items loaded!");
        DushnoFx.load();
        logTime("Effects loaded!");
        DushnoStatusEffects.load();
        logTime("Statuses loaded!");
        DushnoLiquids.load();
        logTime("Liquids loaded!");
        DushnoBulletTypes.load();
        logTime("Bullets loaded!");
        DushnoUnits.load();
        logTime("Units loaded!");
        DushnoBlocks.load();
        DushnoUpgrades.load();
        DushnoLogistics.load();
        DushnoPower.load();
        logTime("Blocks loaded!");
        DushnoTechTree.load();
        logTime("Tech tree loaded!");
        DushnoLoadouts.load();
        logTime("Loadouts loaded!");

        Log.infoTag(tag, "Content loaded!");
    }

    private void logTime(String text){
        Log.infoTag(tag, text + (last > 0 ? " (" + Time.timeSinceNanos(last) / Time.nanosPerMilli + "ms)" : ""));
        last = Time.nanos();
    }
}
