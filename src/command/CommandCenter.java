package command;

import enviroment.EnvironmentAction;
import enviroment.EnvironmentProxy;
import external.ExternalObject;
import module.events.IObserver;
import module.events.ModuleEvent;
import module.types.research.ResearchModule;
import station.Station;
import module.Module;

public class CommandCenter implements IObserver {
    private final Station station;
    private EnvironmentProxy proxy;

    public CommandCenter(Station station) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");

        this.station = station;
    }

    public Station getStation() {
        return station;
    }

    public EnvironmentProxy getProxy() {
        return proxy;
    }

    public void setEnvironmentProxy(EnvironmentProxy proxy) {
        if (proxy == null)
            throw new IllegalArgumentException("Proxy cannot be null");

        this.proxy = proxy;
    }

    public void add(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        station.addModule(module);
        module.subscribe(this);
    }

    public void remove(Module module) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        module.unsubscribe(this);
        station.removeById(module.getId());
    }

    public boolean isActionAllowed(Module module, EnvironmentAction action) {
        if (module == null || action == null) return false;

        if (proxy == null)
            throw new IllegalStateException("Environment proxy is not set");

        boolean allowed = proxy.allows(module, action);

        if (!allowed)
            System.out.println("Action " + action + " denied for module " + module.getId());

        return allowed;
    }

    public boolean conductResearch(Module module, int efficiencyBonus) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        if (efficiencyBonus <= 0)
            throw new IllegalArgumentException("Efficiency bonus must be positive");

        if (!(module instanceof ResearchModule))
            throw new IllegalArgumentException("Module is not a research module");

        if (!isActionAllowed(module, EnvironmentAction.RESEARCH)) return false;

        module.changeEfficiency(efficiencyBonus);

        System.out.println("Research completed for module " + module.getId() +
                ", efficiency increased by " + efficiencyBonus);

        return true;
    }

    public boolean repairModule(Module module, int amount) {
        if (module == null)
            throw new IllegalArgumentException("Module cannot be null");

        if (amount <= 0)
            throw new IllegalArgumentException("Repair amount must be positive");

        if (!isActionAllowed(module, EnvironmentAction.REPAIR))
            return false;

        int current = module.getDurability().getValue();
        int maximum = module.getDurability().getMaxDurability();

        if (current >= maximum) return false;

        int actualRepair = Math.min(amount, maximum - current);

        module.getDurability().repair(actualRepair);

        System.out.println("Module " + module.getId() + " repaired by " + actualRepair);

        return true;
    }

    public void transferEnergy(Module source, Module target, int amount) {
        if (source == null)
            throw new IllegalArgumentException("Source module cannot be null");
        if (target == null)
            throw new IllegalArgumentException("Target module cannot be null");

        if (source == target)
            throw new IllegalArgumentException("Cannot transfer energy to the same module");

        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        if (!isActionAllowed(source, EnvironmentAction.ENERGY_TRANSFER)
                || !isActionAllowed(target, EnvironmentAction.ENERGY_TRANSFER))
            throw new IllegalStateException("Energy transfer is not allowed");

        source.consumeEnergy(amount);

        try {
            target.addEnergy(amount);
        }
        catch (IllegalArgumentException exception) {
            source.addEnergy(amount);
            throw exception;
        }

        System.out.println(
                "Transferred " + amount + " energy from module "
                        + source.getId() + " to module " + target.getId()
        );
    }

    public void subscribeToModules() {
        for (Module module : station) {
            module.subscribe(this);
        }
    }

    public void interact(ExternalObject object, Module module) {
        if (object == null || module == null)
            throw new IllegalArgumentException("Object or module cannot be null");

        object.interact(this, module);
    }

    @Override
    public void onModuleEvent(ModuleEvent event) {
        System.out.format("Module event: %s, module Id: %d, amount: %d%n",
                event.getType(),
                event.getModuleId(),
                event.getAmount());
    }
}
