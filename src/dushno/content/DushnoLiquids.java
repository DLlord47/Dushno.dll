package dushno.content;

import arc.graphics.*;
import mindustry.content.*;
import mindustry.type.*;

public class DushnoLiquids{
    public static Liquid oxygen, helium, heliumGas, plasma, radioactiveWater, steam, deuterium, tritium;

    public static void load(){
        // Liquid oxygen (LOX): cryogenic oxidizer, boiling point ~90 K (-183 C).
        // Not explosive on its own, low viscosity (0.19 mPa*s vs 0.89 for water), lower specific heat than water.
        oxygen = new Liquid("oxygen", Color.valueOf("83c7ff")){{
            coolant = true;
            temperature = 0.08f;
            explosiveness = 0f;
            flammability = 0f;
            heatCapacity = 0.25f;
            viscosity = 0.2f;
            boilPoint = 0.15f;
            gasColor = Color.valueOf("dff1ff");
            effect = StatusEffects.freezing;
            lightColor = Color.valueOf("83c7ff80");
            shownPlanets.add(Planets.serpulo);
        }};

        // Liquid helium (He-4): cryogenic liquid (boils at ~4.2 K), the coldest coolant in the mod.
        // Very low viscosity and density; used for superconductors and as the strongest reactor coolant.
        helium = new Liquid("helium", Color.valueOf("cfefff")){{
            coolant = true;
            temperature = 0.02f;
            heatCapacity = 0.5f;
            viscosity = 0.02f;
            explosiveness = 0f;
            flammability = 0f;
            boilPoint = 0.03f;
            gasColor = Color.valueOf("f2fbff");
            effect = StatusEffects.freezing;
            lightColor = Color.valueOf("cfefff40");
            shownPlanets.add(Planets.serpulo);
        }};

        // Gaseous helium (He-4): inert, non-flammable, very low density and viscosity, high specific heat
        // per mass (5.19 kJ/(kg*K) vs 4.18 for water). This is the D-T fusion ash, a separate gas from liquid helium.
        heliumGas = new Liquid("helium-gas", Color.valueOf("cfefff")){{
            gas = true;
            coolant = false;
            temperature = 0.42f;
            heatCapacity = 0.5f;
            viscosity = 0.05f;
            explosiveness = 0f;
            flammability = 0f;
            gasColor = Color.valueOf("f2fbff");
            effect = StatusEffects.none;
            lightColor = Color.valueOf("cfefff20");
            shownPlanets.add(Planets.serpulo);
        }};

        // From TIRPIS Uranium: liquid-plasma
        plasma = new Liquid("plasma", Color.valueOf("d6f7ff")){{
            gas = true;
            temperature = 3f;
            heatCapacity = 1.7f;
            viscosity = 0.1f;
            explosiveness = 0f;
            flammability = 0f;
            effect = StatusEffects.none;
            shownPlanets.add(Planets.serpulo);
        }};

        // From TIRPIS Uranium: uranium-water
        radioactiveWater = new Liquid("radioactive-water", Color.valueOf("73789a")){{
            heatCapacity = 0.3f;
            temperature = 0.5f;
            viscosity = 0.5f;
            shownPlanets.add(Planets.serpulo);
        }};

        // From the old mod: steam
        steam = new Liquid("steam", Color.valueOf("83c7ff")){{
            gas = true;
            coolant = false;
            temperature = 0.875f;
            viscosity = 1.2f;
            gasColor = Color.valueOf("fdfcfc");
            shownPlanets.add(Planets.serpulo);
        }};

        // Deuterium: stable heavy hydrogen isotope, used as fusion fuel and coolant gas.
        deuterium = new Liquid("deuterium", Color.valueOf("f59ad8")){{
            gas = true;
            coolant = true;
            temperature = 0.25f;
            heatCapacity = 1.8f;
            viscosity = 0.12f;
            explosiveness = 0f;
            flammability = 0f;
            gasColor = Color.valueOf("f9c4e8");
            effect = StatusEffects.freezing;
            lightColor = Color.valueOf("f59ad840");
            shownPlanets.add(Planets.serpulo);
        }};

        // Tritium: radioactive hydrogen isotope, D-T fusion fuel.
        tritium = new Liquid("tritium", Color.valueOf("7bff6a")){{
            gas = true;
            coolant = true;
            temperature = 0.15f;
            heatCapacity = 1.5f;
            viscosity = 0.1f;
            explosiveness = 0.05f;
            flammability = 0.1f;
            gasColor = Color.valueOf("b9ffb0");
            effect = StatusEffects.freezing;
            lightColor = Color.valueOf("7bff6a40");
            shownPlanets.add(Planets.serpulo);
        }};
    }
}
