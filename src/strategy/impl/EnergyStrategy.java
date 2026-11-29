package strategy.impl;

import module.Module;
import module.types.energyRelated.EnergyModule;
import strategy.InteractionStrategy;

public class EnergyStrategy implements InteractionStrategy {

    @Override
    public void apply(Module module, int strength) {
        if (!(module instanceof EnergyModule))
            throw new IllegalArgumentException("Module is not a EnergyModule");

        module.takeDamage(strength);
    }
}
