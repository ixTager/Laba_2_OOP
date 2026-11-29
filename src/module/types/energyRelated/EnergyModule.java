package module.types.energyRelated;

import module.Module;
import module.ModuleState;
import module.moduleData.Capacity;
import module.moduleData.Durability;
import module.moduleData.EnergyConsumption;

public class EnergyModule extends Module {
    public EnergyModule() {
        super(2,
                "EnergyModule",
                ModuleState.ON,
                new Durability(),
                new EnergyConsumption(),
                new Capacity(100));
    }

    public EnergyModule(Module module) {
        super(module);
    }

    @Override
    public Module clone() {
        return new EnergyModule(this);
    }

    @Override
    public String getType() {
        return "EnergyModule";
    }
}
