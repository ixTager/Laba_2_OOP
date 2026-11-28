package module;

import module.events.IObservable;
import module.events.IObserver;
import module.events.ModuleEvent;
import module.events.ModuleEventType;
import module.moduleData.Capacity;
import module.moduleData.Durability;
import module.moduleData.EnergyConsumption;

import java.util.ArrayList;
import java.util.List;

public abstract class Module implements IObservable {
    private int id;
    private String name;
    private int efficiency;
    private ModuleState state;
    private Durability durability;
    private EnergyConsumption energyConsumption;
    private Capacity capacity;
    private final List<IObserver> observers = new ArrayList<>();

    private static int nextId = 0;

    public Module(int efficiency, String name) {
        if (!checkValidEfficiency(efficiency)) throw new IllegalArgumentException("Invalid efficiency");

        this.id = ++nextId;
        this.name = name;
        this.efficiency = efficiency;
        this.state = ModuleState.ON;
        this.durability = new Durability();
        this.energyConsumption = new EnergyConsumption();
        this.capacity = new Capacity();
    }

    public Module(
            int efficiency, String name, ModuleState state, Durability durability,
            EnergyConsumption energyConsumption, Capacity capacity) {
        if (!checkValidEfficiency(efficiency)) throw new IllegalArgumentException("Invalid efficiency");

        this.id = ++nextId;
        this.name = name;
        this.efficiency = efficiency;
        this.state = state;
        this.durability = new Durability(durability.getValue());
        this.energyConsumption = new EnergyConsumption(energyConsumption.getValue());
        this.capacity = new Capacity(capacity.getValue());
    }

    public Module(Module module) {
        this.id = ++nextId;
        this.name = module.name;
        this.efficiency = module.efficiency;
        this.state = module.state;
        this.durability = new Durability(module.durability.getValue());
        this.energyConsumption = new EnergyConsumption(module.energyConsumption.getValue());
        this.capacity = new Capacity(module.capacity.getValue());
    }

    public boolean checkValidEfficiency(int efficiency) {
        return efficiency >= 0 && efficiency <= 100;
    }

    public int getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public int getEfficiency() {
        return this.efficiency;
    }

    public ModuleState getState() {
        return this.state;
    }

    public Durability getDurability() {
        return this.durability;
    }

    public EnergyConsumption getEnergyConsumption() {
        return this.energyConsumption;
    }

    public Capacity getCapacity() {
        return this.capacity;
    }

    public abstract Module clone();

    public abstract String getType();

    public void activate() {
        if (this.state != ModuleState.ON) {
            this.state = ModuleState.ON;
            emitEvent(ModuleEventType.ACTIVATED, 0);
        }
    }

    public void deactivate() {
        if (this.state != ModuleState.OFF) {
            this.state = ModuleState.OFF;
        }
    }

    public void takeDamage(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage cannot be negative");
        }

        if (amount == 0 || durability.getValue() == 0) {
            return;
        }

        int actualDamage = Math.min(amount, durability.getValue());

        durability.decrease(actualDamage);
        emitEvent(ModuleEventType.DAMAGED, actualDamage);

        if (durability.getValue() == 0) {
            emitEvent(ModuleEventType.DESTROYED, actualDamage);
        }
    }

    public void setState(ModuleState state) {
        if (state == null) throw new IllegalArgumentException("ModuleState cannot be null");
        this.state = state;
    }

    protected void emitEvent(ModuleEventType type, int damage) {
        ModuleEvent event = new ModuleEvent(type, this.getId(), damage);
        notifyObservers(event);
    }

    @Override
    public void subscribe(IObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void unsubscribe(IObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(ModuleEvent event) {
        for (IObserver observer : new ArrayList<>(observers)) {
            observer.onModuleEvent(event);
        }
    }
}
