package enviroment.classes;

import enviroment.Environment;
import enviroment.EnvironmentAction;
import module.Module;

public class DeepSpace implements Environment {
    private static final double CONSUMPTION_MULTIPLIER = 1.5;
    private static final int DAMAGE_INTERVAL = 3;
    private static final int DAMAGE_AMOUNT = 1;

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
            module.takeDamage(DAMAGE_AMOUNT);
        }
    }
}
