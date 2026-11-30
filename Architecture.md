## UML-диаграмма классов

```plantuml
@startuml
skinparam classAttributeIconSize 0

abstract class Module {
  - id: int
  - name: String
  - efficiency: int
  - state: ModuleState
  - durability: Durability
  - energyConsumption: EnergyConsumption
  - capacity: Capacity
  - energyReserve: int
  + clone(): Module
  + getType(): String
  + activate(): void
  + deactivate(): void
  + takeDamage(amount): void
  + changeEfficiency(delta): void
  + subscribe(observer): void
  + unsubscribe(observer): void
  + notifyObservers(event): void
}

class ResidentialModule
class EnergyModule
class ResearchModule

class CrewCabin
class MedicalCabin
class SolarModule
class ReactorModule
class BiologyLab
class PhysicsLab

Module <|-- ResidentialModule
Module <|-- EnergyModule
Module <|-- ResearchModule

ResidentialModule <|-- CrewCabin
ResidentialModule <|-- MedicalCabin
EnergyModule <|-- SolarModule
EnergyModule <|-- ReactorModule
ResearchModule <|-- BiologyLab
ResearchModule <|-- PhysicsLab

class Durability
class EnergyConsumption
class Capacity
enum ModuleState

Module *-- Durability
Module *-- EnergyConsumption
Module *-- Capacity
Module --> ModuleState


class Station {
  - maxModules: int
  - modules: List<Module>
  - energyReserve: int
  + addModule(module): void
  + removeById(id): void
  + removeByIndex(index): void
  + transferFrom(source): void
  + sortByEfficiency(): void
  + getIterator(): Iterator
  + findById(id): Module
  + getStationSize(): int
}

class StationIterator {
  - modules: List<Module>
  - current: int
  + hasNext(): boolean
  + next(): Module
}

interface Iterable
interface Iterator

Station ..|> Iterable
StationIterator ..|> Iterator
Station "1" o-- "*" Module
Station ..> StationIterator


interface ModuleFactory {
  + createResidentialModule(): ResidentialModule
  + createEnergyModule(): EnergyModule
  + createResearchModule(name): ResearchModule
}

class StandardModuleFactory
class AdvancedModuleFactory

ModuleFactory <|.. StandardModuleFactory
ModuleFactory <|.. AdvancedModuleFactory

StandardModuleFactory ..> CrewCabin
StandardModuleFactory ..> SolarModule
StandardModuleFactory ..> BiologyLab

AdvancedModuleFactory ..> MedicalCabin
AdvancedModuleFactory ..> ReactorModule
AdvancedModuleFactory ..> PhysicsLab


interface IObservable {
  + subscribe(observer): void
  + unsubscribe(observer): void
  + notifyObservers(event): void
}

interface IObserver {
  + onModuleEvent(event): void
}

class ModuleEvent {
  - type: ModuleEventType
  - timestamp: long
  - moduleId: int
  - amount: int
}

enum ModuleEventType {
  ACTIVATED
  DAMAGED
  ENERGY_CONSUMED
  ENERGY_RECEIVED
  DESTROYED
}

IObservable <|.. Module
IObserver <|.. CommandCenter
Module ..> ModuleEvent
ModuleEvent --> ModuleEventType
CommandCenter ..> ModuleEvent


class CommandCenter {
  - station: Station
  - proxy: EnvironmentProxy
  - totalDamage: int
  - destroyedModuleIds: Set<Integer>
  - pendingRemoval: List<Module>
  + add(module): void
  + remove(module): void
  + setEnvironment(environment): void
  + applyEnvironment(tick): void
  + consumeEnergyForTick(): void
  + flushDestroyed(): void
  + printStats(): void
  + interact(object, module): void
  + transferEnergy(source, target, amount): void
  + conductResearch(module, bonus): boolean
  + repairModule(module, amount): boolean
  + onModuleEvent(event): void
}

CommandCenter --> Station
CommandCenter --> EnvironmentProxy
CommandCenter ..> ExternalObject


interface Environment {
  + getName(): String
  + getConsumptionMultiplier(module): double
  + allows(module, action): boolean
  + applyEffect(module, tick): void
}

class EnvironmentProxy {
  - environment: Environment
  + getName(): String
  + getConsumptionMultiplier(module): double
  + allows(module, action): boolean
  + applyEffect(module, tick): void
}

class EarthOrbit
class DeepSpace
class AsteroidField

enum EnvironmentAction {
  APPLY_EFFECT
  RESEARCH
  ENERGY_TRANSFER
  REPAIR
}

Environment <|.. EnvironmentProxy
Environment <|.. EarthOrbit
Environment <|.. DeepSpace
Environment <|.. AsteroidField

EnvironmentProxy o-- Environment
EnvironmentProxy ..> EnvironmentAction


interface InteractionStrategy {
  + apply(module): void
}

class InteractionStrategies {
  + {static} forModule(module, strength): InteractionStrategy
}

class ResidentialStrategy {
  - strength: int
}
class EnergyStrategy {
  - strength: int
}
class ResearchStrategy {
  - strength: int
}

InteractionStrategy <|.. ResidentialStrategy
InteractionStrategy <|.. EnergyStrategy
InteractionStrategy <|.. ResearchStrategy

InteractionStrategies ..> InteractionStrategy
DeepSpace ..> InteractionStrategies
AsteroidField ..> InteractionStrategies
SolarStorm ..> InteractionStrategies


abstract class ExternalObject {
  - strength: int
  + interact(center, module): void
}

class CargoContainer
class MeteorShower
class SolarStorm
class SpaceAnomaly

ExternalObject <|-- CargoContainer
ExternalObject <|-- MeteorShower
ExternalObject <|-- SolarStorm
ExternalObject <|-- SpaceAnomaly

ExternalObject ..> CommandCenter

@enduml

```