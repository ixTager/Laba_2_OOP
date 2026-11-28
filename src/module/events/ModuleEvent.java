package module.events;

import java.time.Instant;

public class ModuleEvent {
    private final ModuleEventType type;
    private final Instant timestamp;
    private final int moduleId;
    private final int damage;

    public ModuleEvent(ModuleEventType type, int moduleId, int damage) {
        this.type = type;
        this.moduleId = moduleId;
        this.damage = damage;
        this.timestamp = Instant.now();
    }

    public ModuleEventType getType() {
        return type;
    }

    public int getModuleId() {
        return moduleId;
    }

    public int getDamage() {
        return damage;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}