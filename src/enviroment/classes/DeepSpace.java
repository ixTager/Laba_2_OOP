package enviroment.classes;

import enviroment.Environment;
import enviroment.EnvironmentAction;
import module.Module;
import module.types.energyRelated.EnergyModule;
import module.types.research.ResearchModule;
import module.types.residential.ResidentialModule;
import strategy.InteractionStrategy;
import strategy.impl.EnergyStrategy;
import strategy.impl.ResearchStrategy;
import strategy.impl.ResidentialStrategy;

public class DeepSpace implements Environment {
    private static final double CONSUMPTION_MULTIPLIER = 1.5;
    private static final int DAMAGE_INTERVAL = 3;

    private final InteractionStrategy residentialStrategy = new ResidentialStrategy();
    private final InteractionStrategy energyStrategy = new EnergyStrategy();
    private final InteractionStrategy researchStrategy = new ResearchStrategy();

    @Override
    public String getName() {
        return "Deep Space";
    }

    @Override
    public double getConsumptionMultiplier(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null");
        }

        return CONSUMPTION_MULTIPLIER;
    }

    public InteractionStrategy getStrategy(Module module) {
        if (module instanceof ResidentialModule) {
            return residentialStrategy;
        }

        else if (module instanceof EnergyModule) {
            return energyStrategy;
        }

        else if (module instanceof ResearchModule) {
            return researchStrategy;
        }

        else throw new IllegalArgumentException("Unknown module type");
    }

    @Override
    public boolean allows(Module module, EnvironmentAction action) {
        return module != null && action != null;
    }

    @Override
    public void applyEffect(Module module, long tick) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null");
        }

        if (tick < 0) {
            throw new IllegalArgumentException("Tick cannot be negative");
        }

        if (tick > 0 && tick % DAMAGE_INTERVAL == 0) {
            getStrategy(module).apply(module,1 );
        }
    }
}
