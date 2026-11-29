import command.CommandCenter;
import enviroment.EnvironmentAction;
import enviroment.EnvironmentProxy;
import enviroment.classes.AsteroidField;
import enviroment.classes.DeepSpace;
import enviroment.classes.EarthOrbit;
import external.impl.CargoContainer;
import external.impl.MeteorShower;
import external.impl.SolarStorm;
import external.impl.SpaceAnomaly;
import module.events.ModuleEvent;
import module.events.ModuleEventType;
import station.Station;
import module.Module;
import module.ModuleState;
import module.fabric.AdvancedModuleFactory;
import module.fabric.ModuleFactory;
import module.fabric.StandardModuleFactory;

import java.util.ArrayList;
import java.util.List;

public class Test {

    // Сценарий 1
    public void firstScript() {
        System.out.println("\n===== Сценарий 1 =====");

        Station station = new Station(6);

        ModuleFactory standardFactory = new StandardModuleFactory();
        ModuleFactory advancedFactory = new AdvancedModuleFactory();

        station.addModule(standardFactory.createResidentialModule());
        station.addModule(standardFactory.createEnergyModule());
        station.addModule(standardFactory.createResearchModule("BiologyLab"));

        station.addModule(advancedFactory.createResidentialModule());
        station.addModule(advancedFactory.createEnergyModule());
        station.addModule(advancedFactory.createResearchModule("BiologyLab"));

        System.out.println("Модули станции:");

        var iterator = station.getIterator();

        while (iterator.hasNext()) {
            Module module = iterator.next();

            System.out.println(
                    "ID: " + module.getId()
                            + ", тип: " + module.getType()
                            + ", эффективность: " + module.getEfficiency()
                            + ", состояние: " + module.getState()
            );
        }
    }

    // Сценарий 2
    public void secondScript() {
        System.out.println("\n===== Сценарий 2 =====");

        Station original = new Station(5);

        ModuleFactory factory = new StandardModuleFactory();

        original.addModule(factory.createEnergyModule());
        original.addModule(factory.createResearchModule("BiologyLab"));

        Station copy = new Station(original);

        Module originalModule = original.getIterator().next();
        Module copiedModule = copy.getIterator().next();

        System.out.println("Оригинал и копия — разные объекты: "
                + (originalModule != copiedModule));

        copiedModule.deactivate();

        System.out.println("Состояние модуля оригинала: "
                + originalModule.getState());
        System.out.println("Состояние модуля копии: "
                + copiedModule.getState());
    }

    // Сценарий 3
    public void thirdScript() {
        System.out.println("\n===== Сценарий 3 =====");

        Station source = new Station(5);
        Station destination = new Station(5);

        ModuleFactory factory = new StandardModuleFactory();

        source.addModule(factory.createEnergyModule());
        source.addModule(factory.createResearchModule("BiologyLab"));

        Module moduleBeforeTransfer = source.getIterator().next();

        destination.transferFrom(source);

        Module moduleAfterTransfer = destination.getIterator().next();

        System.out.println("Объект модуля сохранён: " + (moduleBeforeTransfer == moduleAfterTransfer));
    }

    // Сценарий 4
    public void fourthScript() {
        System.out.println("\n===== Сценарий 4 =====");
        Station station = new Station(5);

        ModuleFactory standardFactory = new StandardModuleFactory();
        ModuleFactory advancedFactory = new AdvancedModuleFactory();

        station.addModule(standardFactory.createEnergyModule());
        station.addModule(advancedFactory.createEnergyModule());
        station.addModule(standardFactory.createResearchModule("BiologyLab"));

        System.out.println("Исходный список:");
        printModules(station);

        Module module = station.getIterator().next();

        module.activate();
        System.out.println("После активации: " + module.getState());

        module.deactivate();
        System.out.println("После деактивации: " + module.getState());

        module.setState(ModuleState.REPAIR);
        System.out.println("После смены состояния: " + module.getState());

        station.sortByEfficiency();

        System.out.println("После сортировки по эффективности:");
        printModules(station);
    }

    // Сценарий 5
    public void fifthScript() {
        System.out.println("\n===== Сценарий 5 =====");
        Station station = new Station(2);

        ModuleFactory factory = new StandardModuleFactory();

        Module first = factory.createEnergyModule();
        Module second = factory.createResearchModule("BiologyLab");

        station.addModule(first);
        station.addModule(second);

        station.removeById(first.getId());

        station.removeByIndex(0);

        try {
            station.addModule(factory.createEnergyModule());
            station.addModule(factory.createResearchModule("BiologyLab"));
            station.addModule(factory.createResidentialModule());

            System.out.println("Ошибка: вместимость не ограничена!");
        } catch (IllegalArgumentException exception) {
            System.out.println(
                    "Ограничение вместимости работает: "
                            + exception.getMessage()
            );
        }
    }

    // Iterator Test
    public void iteratorTest() {
        System.out.println("\n===== Проверка итераторов =====");

        Station station = new Station(3);

        ModuleFactory factory = new StandardModuleFactory();

        station.addModule(factory.createEnergyModule());
        station.addModule(factory.createResearchModule("BiologyLab"));

        var iterator1 = station.getIterator();
        var iterator2 = station.getIterator();

        Module first = iterator1.next();
        Module second = iterator2.next();

        System.out.println("Первый итератор: " + first.getId());
        System.out.println("Второй итератор: " + second.getId());

        System.out.println(
                "Итераторы независимы: " +
                        (first.getId() == second.getId())
        );
    }

    // Observer test
    public void observerTest() {
        System.out.println("\n===== Проверка Observer =====");

        Station station = new Station(3);
        ModuleFactory factory = new StandardModuleFactory();

        Module module = factory.createEnergyModule();
        station.addModule(module);

        CommandCenter center = new CommandCenter(station);
        center.subscribeToModules();

        module.deactivate();
        center.remove(module);

        System.out.println("Проверка после удаления модуля:");

        module.activate();
    }

    public void proxyTest() {
        System.out.println("\n===== Проверка EnvironmentProxy =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module researchModule = factory.createResearchModule("BiologyLab");

        CommandCenter center = new CommandCenter(station);
        center.add(researchModule);

        center.setEnvironmentProxy(
                new EnvironmentProxy(new AsteroidField())
        );

        System.out.println(
                "Исследование разрешено: " +
                        center.isActionAllowed(researchModule, EnvironmentAction.RESEARCH)
        );

        System.out.println(
                "Передача энергии разрешена: " +
                        center.isActionAllowed(researchModule, EnvironmentAction.ENERGY_TRANSFER)
        );

        System.out.println(
                "Ремонт разрешён: " +
                        center.isActionAllowed(researchModule, EnvironmentAction.REPAIR)
        );
    }

    public void solarStormTest() {
        System.out.println("\n===== Проверка SolarStorm =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module module = factory.createResidentialModule();

        CommandCenter center = new CommandCenter(station);
        center.add(module);

        int before = module.getDurability().getValue();

        SolarStorm storm = new SolarStorm(5);
        center.interact(storm, module);

        int after = module.getDurability().getValue();

        System.out.println("Прочность до бури: " + before);
        System.out.println("Прочность после бури: " + after);
    }

    // Meteor Shower
    public void meteorShowerTest() {
        System.out.println("\n===== Проверка MeteorShower =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module first = factory.createResidentialModule();
        Module second = factory.createEnergyModule();
        Module third = factory.createResearchModule("BiologyLab");

        CommandCenter center = new CommandCenter(station);

        center.add(first);
        center.add(second);
        center.add(third);

        int firstBefore = first.getDurability().getValue();
        int secondBefore = second.getDurability().getValue();
        int thirdBefore = third.getDurability().getValue();

        MeteorShower shower = new MeteorShower(1);
        center.interact(shower, first);

        System.out.println("Жилой модуль: "
                + firstBefore + " -> " + first.getDurability().getValue());

        System.out.println("Энергетический модуль: "
                + secondBefore + " -> " + second.getDurability().getValue());

        System.out.println("Исследовательский модуль: "
                + thirdBefore + " -> " + third.getDurability().getValue());
    }

    // Cargo Container
    public void cargoContainerTest() {
        System.out.println("\n===== Проверка CargoContainer =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module module = factory.createEnergyModule();

        CommandCenter center = new CommandCenter(station);
        center.add(module);

        System.out.println(
                "Энергия до доставки: " + station.getEnergyReserve()
        );

        CargoContainer cargo = new CargoContainer(100);
        center.interact(cargo, module);

        System.out.println(
                "Энергия после доставки: " + station.getEnergyReserve()
        );
    }

    // Space Anomaly
    public void spaceAnomalyTest() {
        System.out.println("\n===== Проверка SpaceAnomaly =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module module = factory.createEnergyModule();

        CommandCenter center = new CommandCenter(station);
        center.add(module);

        int before = module.getEfficiency();

        SpaceAnomaly anomaly = new SpaceAnomaly(3);
        center.interact(anomaly, module);

        int after = module.getEfficiency();

        System.out.println("Эффективность до аномалии: " + before);
        System.out.println("Эффективность после аномалии: " + after);
    }

    public void energyTransferTest() {
        System.out.println("\n===== Проверка передачи энергии =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module source = factory.createEnergyModule();
        Module target = factory.createEnergyModule();

        CommandCenter center = new CommandCenter(station);
        center.add(source);
        center.add(target);

        center.setEnvironmentProxy(
                new EnvironmentProxy(new EarthOrbit())
        );

        source.addEnergy(50);

        System.out.println("Энергия источника до передачи: "
                + source.getEnergyReserve());

        System.out.println("Энергия получателя до передачи: "
                + target.getEnergyReserve());

        center.transferEnergy(source, target, 20);

        System.out.println("Энергия источника после передачи: "
                + source.getEnergyReserve());

        System.out.println("Энергия получателя после передачи: "
                + target.getEnergyReserve());
    }

    public void researchThroughProxyTest() {
        System.out.println("\n===== Проверка исследования через Proxy =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module researchModule = factory.createResearchModule("BiologyLab");

        CommandCenter center = new CommandCenter(station);
        center.add(researchModule);

        center.setEnvironmentProxy(
                new EnvironmentProxy(new AsteroidField())
        );

        int before = researchModule.getEfficiency();

        boolean asteroidResult =
                center.conductResearch(researchModule, 2);

        System.out.println("Исследование в AsteroidField: " + asteroidResult);
        System.out.println("Эффективность: " + before + " -> "
                + researchModule.getEfficiency());

        center.setEnvironmentProxy(
                new EnvironmentProxy(new EarthOrbit())
        );

        boolean earthResult =
                center.conductResearch(researchModule, 2);

        System.out.println("Исследование в EarthOrbit: " + earthResult);
        System.out.println("Итоговая эффективность: "
                + researchModule.getEfficiency());
    }

    public void repairThroughProxyTest() {
        System.out.println("\n===== Проверка ремонта через Proxy =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        Module module = factory.createEnergyModule();

        CommandCenter center = new CommandCenter(station);
        center.add(module);

        center.setEnvironmentProxy(
                new EnvironmentProxy(new EarthOrbit())
        );

        int beforeDamage = module.getDurability().getValue();

        module.takeDamage(1);

        System.out.println("Прочность после повреждения: "
                + module.getDurability().getValue());

        boolean result = center.repairModule(module, 1);

        System.out.println("Ремонт выполнен: " + result);
        System.out.println("Прочность до повреждения: " + beforeDamage);
        System.out.println("Прочность после ремонта: "
                + module.getDurability().getValue());
    }

    public void earthOrbitScenarioTest() {
        System.out.println("\n===== Сценарий станции: EarthOrbit =====");

        Station station = new Station(6);

        ModuleFactory standardFactory = new StandardModuleFactory();
        ModuleFactory advancedFactory = new AdvancedModuleFactory();

        CommandCenter center = new CommandCenter(station);

        center.setEnvironmentProxy(new EnvironmentProxy(new EarthOrbit()));

        center.add(standardFactory.createResidentialModule());
        center.add(standardFactory.createEnergyModule());
        center.add(standardFactory.createResearchModule("BiologyLab"));

        center.add(advancedFactory.createResidentialModule());
        center.add(advancedFactory.createEnergyModule());
        center.add(advancedFactory.createResearchModule("PhysicsLab"));

        System.out.println("Окружение: " + center.getProxy().getName());
        System.out.println("Количество модулей: " + station.getStationSize());

        for (Module module : station) {
            double multiplier =
                    center.getProxy().getConsumptionMultiplier(module);

            System.out.println(
                    "Модуль: " + module.getType()
                            + ", ID: " + module.getId()
                            + ", эффективность: " + module.getEfficiency()
                            + ", множитель потребления: " + multiplier
            );

            center.getProxy().applyEffect(module, 1);
        }
    }

    public void deepSpaceScenarioTest() {
        System.out.println("\n===== Сценарий станции: DeepSpace =====");

        Station station = new Station(6);

        ModuleFactory standardFactory = new StandardModuleFactory();
        ModuleFactory advancedFactory = new AdvancedModuleFactory();

        CommandCenter center = new CommandCenter(station);

        center.setEnvironmentProxy(
                new EnvironmentProxy(new DeepSpace())
        );

        center.add(standardFactory.createResidentialModule());
        center.add(standardFactory.createEnergyModule());
        center.add(standardFactory.createResearchModule("BiologyLab"));

        center.add(advancedFactory.createResidentialModule());
        center.add(advancedFactory.createEnergyModule());
        center.add(advancedFactory.createResearchModule("PhysicsLab"));

        System.out.println("Окружение: " + center.getProxy().getName());

        for (Module module : station) {
            double multiplier =
                    center.getProxy().getConsumptionMultiplier(module);

            System.out.println(
                    module.getType()
                            + ", ID: " + module.getId()
                            + ", множитель потребления: " + multiplier
            );
        }

        for (long tick = 1; tick <= 3; tick++) {
            System.out.println("\nТакт времени: " + tick);

            for (Module module : station) {
                center.getProxy().applyEffect(module, tick);
            }
        }

        System.out.println("\nСостояние модулей после воздействия DeepSpace:");

        for (Module module : station) {
            System.out.println(module.getType() + ", ID: " + module.getId() +
                            ", прочность: " + module.getDurability().getValue());
        }
    }

    public void safeRemovalTest() {
        System.out.println("\n===== Проверка безопасного удаления =====");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        CommandCenter center = new CommandCenter(station);

        center.add(factory.createResidentialModule());
        center.add(factory.createEnergyModule());
        center.add(factory.createResearchModule("BiologyLab"));

        List<Module> modulesToRemove = new ArrayList<>();

        for (Module module : station) {
            modulesToRemove.add(module);
        }

        for (Module module : modulesToRemove) {
            center.remove(module);
        }

        System.out.println(
                "Модулей после удаления: " + station.getStationSize()
        );
    }

    private void printModules(Station station) {
        var iterator = station.getIterator();

        while (iterator.hasNext()) {
            Module module = iterator.next();

            System.out.println(
                    "ID: " + module.getId()
                            + ", тип: " + module.getType()
                            + ", эффективность: " + module.getEfficiency()
                            + ", состояние: " + module.getState()
            );
        }
    }

    public static void main(String[] args) {
        Test test = new Test();
        Station emptyStation = new Station(5);

        for (Module module : emptyStation) {
            System.out.println(module.getName());
        }

        System.out.println("Empty station checked");

        test.firstScript();
        test.secondScript();
        test.thirdScript();
        test.fourthScript();
        test.fifthScript();

        test.iteratorTest();
        test.observerTest();
        test.proxyTest();
        test.solarStormTest();
        test.meteorShowerTest();
        test.cargoContainerTest();
        test.spaceAnomalyTest();
        test.energyTransferTest();
        test.researchThroughProxyTest();
        test.repairThroughProxyTest();
        test.earthOrbitScenarioTest();
        test.deepSpaceScenarioTest();
        test.safeRemovalTest();
    }
}
