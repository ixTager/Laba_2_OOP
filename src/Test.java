import command.CommandCenter;
import enviroment.EnvironmentAction;
import enviroment.EnvironmentProxy;
import enviroment.classes.AsteroidField;
import module.events.ModuleEvent;
import module.events.ModuleEventType;
import station.Station;
import module.Module;
import module.ModuleState;
import module.fabric.AdvancedModuleFactory;
import module.fabric.ModuleFactory;
import module.fabric.StandardModuleFactory;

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

        module.notifyObservers(
                new ModuleEvent(ModuleEventType.ACTIVATED, module.getId(), 0)
        );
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
    }
}
