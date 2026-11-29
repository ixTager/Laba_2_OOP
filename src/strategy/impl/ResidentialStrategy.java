package strategy.impl;

import module.Module;
import module.types.residential.ResidentialModule;
import strategy.InteractionStrategy;

public class ResidentialStrategy implements InteractionStrategy {

    @Override
    public void apply(Module module, int strength) {
        if (!(module instanceof ResidentialModule))
            throw new IllegalArgumentException("Module is not a ResidentialModule");

        module.takeDamage(strength);
    }
}
