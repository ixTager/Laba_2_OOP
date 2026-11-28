package command;

import enviroment.EnvironmentAction;
import enviroment.EnvironmentProxy;
import external.ExternalObject;
import module.events.Observer;
import module.events.ModuleEvent;
import station.Station;
import module.Module;

public class CommandCenter implements Observer {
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
        System.out.format("Module event: %s, module Id: %s, damage: %d\n",
                event.getType(), event.getModuleId(), event.getDamage());
    }
}
