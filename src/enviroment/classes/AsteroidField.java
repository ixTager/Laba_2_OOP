package enviroment.classes;

import enviroment.Environment;
import enviroment.EnvironmentAction;
import module.Module;

public class AsteroidField implements Environment {
    private static final int DAMAGE_AMOUNT = 2;

    @Override
    public String getName() {
        return "Asteroid Field";
    }

    @Override
    public double getConsumptionMultiplier(Module module) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null");
        }

        return 1.0;
    }

    @Override
    public boolean allows(Module module, EnvironmentAction action) {
        if (module == null || action == null) {
            return false;
        }

        if (action == EnvironmentAction.RESEARCH) {
            return false;
        }

        return true;
    }

    @Override
    public void applyEffect(Module module, long tick) {
        if (module == null) {
            throw new IllegalArgumentException("Module cannot be null");
        }

        if (tick < 0) {
            throw new IllegalArgumentException("Tick cannot be negative");
        }

        module.takeDamage(DAMAGE_AMOUNT);
    }
}
