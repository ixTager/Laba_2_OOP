package strategy.impl;

import module.Module;
import module.types.research.ResearchModule;
import strategy.InteractionStrategy;

public class ResearchStrategy implements InteractionStrategy {

    @Override
    public void apply(Module module) {
        if (!(module instanceof ResearchModule))
            throw new IllegalArgumentException("Module is not a ResearchModule");

        module.takeDamage(3);
    }
}
