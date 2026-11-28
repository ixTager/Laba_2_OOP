package enviroment;

import module.Module;

public class EnvironmentProxy implements Environment {
    private final Environment environment;

    public EnvironmentProxy(Environment environment) {
        if (environment == null)
            throw new IllegalArgumentException("Environment cannot be null");

        this.environment = environment;
    }

    @Override
    public String getName() {
        return environment.getName();
    }

    @Override
    public double getConsumptionMultiplier(Module module) {
        return environment.getConsumptionMultiplier(module);
    }

    @Override
    public boolean allows(Module module, EnvironmentAction action) {
        return environment.allows(module, action);
    }

    @Override
    public void applyEffect(Module module, long tick) {
        if (module == null || !allows(module, EnvironmentAction.APPLY_EFFECT)) {
            System.out.println("Module " + module.getName() + " does not allow EFFECT");
            return;
        }
        environment.applyEffect(module, tick);
    }

}
