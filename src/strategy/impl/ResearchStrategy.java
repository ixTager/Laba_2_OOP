package strategy.impl;

import module.Module;
import module.types.research.ResearchModule;
import strategy.InteractionStrategy;

public class ResearchStrategy implements InteractionStrategy {

    @Override
    public void apply(Module module, int strength) {
        if (!(module instanceof ResearchModule))
            throw new IllegalArgumentException("Module is not a ResearchModule");

        module.takeDamage(strength);
    }
}
