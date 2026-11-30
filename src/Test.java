
import command.Command;
import command.CommandCenter;
import environment.Environment;
import environment.EnvironmentAction;
import facade.StationFacade;
import handler.*;
import mediator.DefaultStationMediator;
import mediator.StationMediator;
import module.Module;
import module.fabric.AdvancedModuleFactory;
import module.fabric.ModuleFactory;
import module.fabric.StandardModuleFactory;
import station.Station;

public class Test {

    private static final int STATION_CAPACITY = 10;

    private Environment createTestEnvironment() {
        return new Environment() {
            @Override
            public String getName() {
                return "Test environment";
            }

            @Override
            public double getConsumptionMultiplier(Module module) {
                return 1.0;
            }

            @Override
            public boolean allows(Module module, EnvironmentAction action) {
                return true;
            }

            @Override
            public void applyEffect(Module module, long tick) {}
        };
    }

    private StationFacade createFacade(Station station,
            CommandCenter commandCenter,
            ModuleFactory factory) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");
        if (commandCenter == null)
            throw new IllegalArgumentException("CommandCenter cannot be null");
        if (factory == null)
            throw new IllegalArgumentException("ModuleFactory cannot be null");

        commandCenter.setEnvironment(createTestEnvironment());

        StationMediator mediator = new DefaultStationMediator(station, commandCenter, factory);

        return new StationFacade(mediator);
    }

    private Handler createHandlerChain(StationFacade facade) {
        Handler activate = new ActivateHandler(facade);

        activate.setNext(new DeactivateHandler(facade))
                .setNext(new MoveHandler(facade))
                .setNext(new RepairHandler(facade))
                .setNext(new EnergyHandler(facade))
                .setNext(new ResearchHandler(facade))
                .setNext(new BuildHandler(facade))
                .setNext(new StatusHandler(facade))
                .setNext(new HelpHandler());

        return activate;
    }

    private void executeCommand(Handler handler, String input) {
        System.out.println("\n> " + input);

        try {
            Command command = handler.handle(input);
            command.execute();
        }
        catch (Exception exception) {
            System.out.println("Ошибка: " + exception.getMessage());
        }
    }

    private Module stationModule(Station station, int index) {
        int currentIndex = 0;

        for (Module module : station) {
            if (currentIndex == index) {
                return module;
            }

            currentIndex++;
        }

        throw new IllegalArgumentException("Invalid module index: " + index);
    }

    // Сценарий 1. Создание и активация модулей
    public void firstScript() {
        System.out.println("\n===== Сценарий 1 =====");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(
                station,
                commandCenter,
                new StandardModuleFactory()
        );

        Handler handler = createHandlerChain(facade);

        executeCommand(handler, "build solar Солнечная_панель");
        executeCommand(handler, "build crew Жилой_отсек_А");

        executeCommand(handler, "activate 0");
        executeCommand(handler, "activate 1");

        executeCommand(handler, "status");

        System.out.println("\nПроверка активации:");

        if (commandCenter.getActivations() == 2)
            System.out.println("Обе команды активации выполнены успешно.");
        else
            System.out.println("Ошибка при активации модулей.");

    }

    // Сценарий 2. Повреждение, ремонт и распределение энергии.
    public void repairAndEnergyTest() {
        System.out.println("\n===== Сценарий 2 =====");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(station, commandCenter, new StandardModuleFactory());

        Handler handler = createHandlerChain(facade);

        executeCommand(handler, "build solar Солнечная_панель");

        Module target = stationModule(station, 0);

        int durabilityBeforeDamage = target.getDurability().getValue();

        target.takeDamage(5);

        int durabilityAfterDamage = target.getDurability().getValue();

        System.out.println("Прочность до повреждения: " + durabilityBeforeDamage);
        System.out.println("Прочность после повреждения: " + durabilityAfterDamage);

        executeCommand(handler, "repair 0");

        int durabilityAfterRepair = target.getDurability().getValue();

        System.out.println("Прочность после ремонта: " + durabilityAfterRepair);

        if (durabilityAfterRepair > durabilityAfterDamage) {
            System.out.println("Ремонт выполнен успешно.");
        }
        else {
            System.out.println("Ремонт не выполнен.");
        }

        int capacity = target.getCapacity().getValue();

        station.addEnergy(capacity);

        int energyBefore = target.getEnergyReserve();

        executeCommand(handler, "energy 0 25");

        int energyAfter = target.getEnergyReserve();

        System.out.println("Энергия до распределения: " + energyBefore);
        System.out.println("Энергия после распределения: " + energyAfter);
        System.out.println("Резерв станции: " + station.getEnergyReserve());

        if (energyAfter > energyBefore)
            System.out.println("Распределение энергии выполнено успешно.");
        else
            System.out.println("Энергия не была распределена.");

        executeCommand(handler, "status");
    }

    // Сценарий 3. Перемещение модуля и запуск исследования.
    public void secondScript() {
        System.out.println("\n========== СЦЕНАРИЙ 3: ИССЛЕДОВАНИЕ ==========");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(
                station,
                commandCenter,
                new StandardModuleFactory()
        );

        Handler handler = createHandlerChain(facade);

        executeCommand(handler, "build solar Солнечная_панель");
        executeCommand(handler, "build crew Жилой_отсек");
        executeCommand(handler, "build biology Биолаборатория");

        executeCommand(handler, "move 2 0");

        executeCommand(handler, "status");

        Module laboratory = stationModule(station, 0);

        int efficiencyBefore = laboratory.getEfficiency();

        executeCommand(handler, "research 0");

        int efficiencyAfter = laboratory.getEfficiency();

        System.out.println("Эффективность до исследования: " + efficiencyBefore);
        System.out.println("Эффективность после исследования: " + efficiencyAfter);

        if (efficiencyAfter > efficiencyBefore) {
            System.out.println("Исследование успешно завершено.");
        } else {
            System.out.println("Исследование не изменило эффективность.");
        }

        executeCommand(handler, "status");
    }

    // Сценарий 4. Взаимодействие через Mediator.
    public void mediatorTest() {
        System.out.println("\n========== СЦЕНАРИЙ 4: MEDIATOR ==========");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(
                station,
                commandCenter,
                new AdvancedModuleFactory()
        );

        Handler handler = createHandlerChain(facade);

        executeCommand(handler, "build solar Реактор");
        executeCommand(handler, "build biology Физическая_лаборатория");

        Module reactor = stationModule(station, 0);
        Module laboratory = stationModule(station, 1);

        int energyToAdd = Math.min(10, reactor.getCapacity().getValue());

        if (energyToAdd > 0) {
            reactor.addEnergy(energyToAdd);
        }

        int freeCapacity = laboratory.getCapacity().getValue()
                - laboratory.getEnergyReserve();

        int transferAmount = Math.min(
                5,
                Math.min(reactor.getEnergyReserve(), freeCapacity)
        );

        if (transferAmount > 0) {
            int energyBefore = laboratory.getEnergyReserve();

            facade.transferEnergy(0, 1, transferAmount);

            int energyAfter = laboratory.getEnergyReserve();

            if (energyAfter > energyBefore) {
                System.out.println("Лаборатория получила энергию от реактора.");
            } else {
                System.out.println("Передача энергии не состоялась.");
            }
        } else {
            System.out.println("Недостаточно энергии или свободной вместимости.");
        }

        int damageEventsBefore = commandCenter.getDamageEvents();

        laboratory.takeDamage(1);

        int damageEventsAfter = commandCenter.getDamageEvents();

        if (damageEventsAfter > damageEventsBefore) {
            System.out.println("Командный центр получил уведомление о повреждении.");
        } else {
            System.out.println("Событие повреждения не зарегистрировано.");
        }

        executeCommand(handler, "status");

        commandCenter.printStats();
    }

    // Сценарий 5. Проверка обработки ошибочных команд.
    public void handlerErrorTest() {
        System.out.println("\n========== СЦЕНАРИЙ 5: ПРОВЕРКА ОШИБОК ==========");

        Station station = new Station(STATION_CAPACITY);
        CommandCenter commandCenter = new CommandCenter(station);

        StationFacade facade = createFacade(
                station,
                commandCenter,
                new StandardModuleFactory()
        );

        Handler handler = createHandlerChain(facade);

        executeCommand(handler, "activate abc");
        executeCommand(handler, "energy 0 150");
        executeCommand(handler, "unknown");
        executeCommand(handler, "move 0");
    }

    public static void main(String[] args) {
        Test test = new Test();

        test.firstScript();
        test.repairAndEnergyTest();
        test.secondScript();
        test.mediatorTest();
        test.handlerErrorTest();
    }
}
