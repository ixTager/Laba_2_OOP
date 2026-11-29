package external.impl;

import command.CommandCenter;
import external.ExternalObject;
import module.Module;
import module.types.energyRelated.EnergyModule;
import module.types.research.ResearchModule;
import module.types.residential.ResidentialModule;
import strategy.InteractionStrategy;
import strategy.impl.EnergyStrategy;
import strategy.impl.ResearchStrategy;
import strategy.impl.ResidentialStrategy;

public class SolarStorm extends ExternalObject {
    private final InteractionStrategy residentialStrategy = new ResidentialStrategy();
    private final InteractionStrategy energyStrategy = new EnergyStrategy();
    private final InteractionStrategy researchStrategy = new ResearchStrategy();

    public SolarStorm(int strength) {
        super("Solar Storm", strength);
    }

    @Override
    public void interact(CommandCenter center, Module module) {
        if (center == null)
            throw new NullPointerException("CommandCenter is null");
        if (module == null)
            throw new NullPointerException("Module is null");

        if (module instanceof ResidentialModule) {
            residentialStrategy.apply(module, getStrength());
        }
        else if (module instanceof EnergyModule) {
            energyStrategy.apply(module, getStrength());
        }
        else if (module instanceof ResearchModule) {
            researchStrategy.apply(module, getStrength());
        }
        else throw new IllegalArgumentException("Unknown module category");

        System.out.println("Solar storm affected module: " + module.getId());
    }
}
