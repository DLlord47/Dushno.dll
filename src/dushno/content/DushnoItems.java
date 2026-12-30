package dushno.content;

import arc.graphics.*;
import mindustry.content.*;
import mindustry.type.*;

public class DushnoItems{
    public static Item aluminium, aluminiumAlloy, lithium, uranium238, uranium235, plutonium, carbonFiber, advancedConductor, superconductor, quartz, gold, reinforcedGlass,
        conductivePlate, conductivePanel, thermoshield, radolite;

    public static void load(){
        aluminium = new Item("aluminium", Color.valueOf("e6e2d3")){{
            hardness = 2;
            cost = 0.7f;
            healthScaling = 0.2f;
            shownPlanets.add(Planets.serpulo);
        }};

        aluminiumAlloy = new Item("aluminium-alloy", Color.valueOf("d8cfc0")){{
            hardness = 3;
            cost = 1.5f;
            healthScaling = 0.6f;
            shownPlanets.add(Planets.serpulo);
        }};

        lithium = new Item("lithium", Color.valueOf("dbe7ee")){{
            hardness = 3;
            cost = 1.4f;
            charge = 0.5f;
            flammability = 0.35f;
            explosiveness = 0.1f;
            healthScaling = 0.1f;
            shownPlanets.add(Planets.serpulo);
        }};

        uranium238 = new Item("uranium-238", Color.valueOf("545873")){{
            hardness = 4;
            cost = 1.2f;
            radioactivity = 0.6f;
            healthScaling = 0.3f;
            shownPlanets.add(Planets.serpulo);
        }};

        uranium235 = new Item("uranium-235", Color.valueOf("1baebb")){{
            hardness = 4;
            cost = 2.0f;
            radioactivity = 2.0f;
            charge = 0.3f;
            healthScaling = 0.5f;
            shownPlanets.add(Planets.serpulo);
        }};

        plutonium = new Item("plutonium", Color.valueOf("6ed86e")){{
            hardness = 5;
            cost = 2.6f;
            radioactivity = 2.6f;
            explosiveness = 0.1f;
            healthScaling = 0.8f;
            shownPlanets.add(Planets.serpulo);
        }};

        carbonFiber = new Item("carbon-fiber", Color.valueOf("8b949e")){{
            hardness = 3;
            cost = 1.8f;
            explosiveness = 0.1f;
            flammability = 0.15f;
            healthScaling = 0.5f;
            shownPlanets.add(Planets.serpulo);
        }};

        advancedConductor = new Item("advanced-conductor", Color.valueOf("e8d174")){{
            hardness = 4;
            cost = 2.0f;
            charge = 1.4f;
            healthScaling = 0.3f;
            shownPlanets.add(Planets.serpulo);
        }};

        superconductor = new Item("superconductor", Color.valueOf("7fe5e0")){{
            hardness = 4;
            cost = 2.8f;
            charge = 2.5f;
            healthScaling = 0.4f;
            shownPlanets.add(Planets.serpulo);
        }};

        // From Vanilla Expansion: quartz (for improved glass), gold (electrical contacts, rare dismantler drop).
        quartz = new Item("quartz", Color.valueOf("f0d7d7")){{
            hardness = 3;
            cost = 1.1f;
            shownPlanets.add(Planets.serpulo);
        }};

        gold = new Item("gold", Color.valueOf("f6d36b")){{
            hardness = 2;
            cost = 1.7f;
            shownPlanets.add(Planets.serpulo);
        }};

        reinforcedGlass = new Item("reinforced-glass", Color.valueOf("bfe9ff")){{
            hardness = 4;
            cost = 1.8f;
            healthScaling = 0.4f;
            shownPlanets.add(Planets.serpulo);
        }};

        // Composites (stage 4+): each material is used for its own purposes.
        conductivePlate = new Item("conductive-plate", Color.valueOf("9fe0c8")){{
            hardness = 3;
            cost = 1.6f;
            charge = 0.8f;
            healthScaling = 0.3f;
            shownPlanets.add(Planets.serpulo);
        }};

        conductivePanel = new Item("conductive-panel", Color.valueOf("6fbfc9")){{
            hardness = 4;
            cost = 2.6f;
            charge = 1.6f;
            healthScaling = 0.6f;
            shownPlanets.add(Planets.serpulo);
        }};

        thermoshield = new Item("thermoshield", Color.valueOf("e8a15c")){{
            hardness = 4;
            cost = 2.8f;
            healthScaling = 0.9f;
            shownPlanets.add(Planets.serpulo);
        }};

        // Radolite is a dense lead-based composite used as a radiation shield (stronger than lead), not a radiation source.
        radolite = new Item("radolite", Color.valueOf("8397b5")){{
            hardness = 5;
            cost = 3.4f;
            charge = 0.2f;
            healthScaling = 1.0f;
            shownPlanets.add(Planets.serpulo);
        }};

        // Tungsten already exists as a vanilla item; the Serpulo ore reuses it instead of duplicating the material.
        Items.tungsten.shownPlanets.add(Planets.serpulo);
        if(!Items.serpuloItems.contains(Items.tungsten)){
            Items.serpuloItems.add(Items.tungsten);
        }
    }
}
