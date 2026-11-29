import command.CommandCenter;
import environment.EnvironmentAction;
import environment.EnvironmentProxy;
import environment.classes.AsteroidField;
import environment.classes.DeepSpace;
import environment.classes.EarthOrbit;
import external.impl.CargoContainer;
import external.impl.MeteorShower;
import external.impl.SolarStorm;
import external.impl.SpaceAnomaly;
import module.ModuleState;
import station.Station;
import module.Module;
import module.fabric.AdvancedModuleFactory;
import module.fabric.ModuleFactory;
import module.fabric.StandardModuleFactory;
import strategy.InteractionStrategies;
import strategy.impl.EnergyStrategy;

import java.util.Iterator;

public class Test {

    // Сценарий 1: командный центр, модули, EarthOrbit, статистика
    public void firstScript() {
        System.out.println("\n===== Сценарий 1: CommandCenter + EarthOrbit =====");

        Station station = new Station(6);
        CommandCenter center = new CommandCenter(station);

        ModuleFactory standardFactory = new StandardModuleFactory();
        ModuleFactory advancedFactory = new AdvancedModuleFactory();

        center.add(standardFactory.createResidentialModule());
        center.add(standardFactory.createEnergyModule());
        center.add(standardFactory.createResearchModule("BiologyLab"));

        center.add(advancedFactory.createResidentialModule());
        center.add(advancedFactory.createEnergyModule());
        center.add(advancedFactory.createResearchModule("PhysicsLab"));

        center.setEnvironment(new EarthOrbit());
        station.addEnergy(100);

        center.consumeEnergyForTick();
        center.applyEnvironment(3);
        center.printStats();

        if (center.getStation() == station)
            System.out.println("Центр использует ту же станцию, второго хранилища нет");
        else
            System.out.println("Ошибка: у центра другое хранилище модулей");

        if (center.getTotalDamage() == 0)
            System.out.println("EarthOrbit не повреждает модули");
        else
            System.out.println("Ошибка: EarthOrbit нанёс урон: " + center.getTotalDamage());

        int base = 0;
        for (Module module : station) {
            base += module.getEnergyConsumption().getValue();
        }

        if (center.getStationEnergyConsumed() == base)
            System.out.println("EarthOrbit: множитель 1, расход равен базовому (" + base + ")");
        else
            System.out.println("Ошибка: расход " + center.getStationEnergyConsumed() + ", ожидалось " + base);
    }

    // Сценарий 2: DeepSpace через EnvironmentProxy, уведомления в CommandCenter
    public void secondScript() {
        System.out.println("\n===== Сценарий 2: DeepSpace через EnvironmentProxy =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        center.add(factory.createResidentialModule());
        center.add(factory.createEnergyModule());
        center.add(factory.createResearchModule("BiologyLab"));

        station.addEnergy(100);
        center.setEnvironment(new DeepSpace());

        int base = 0;
        for (Module module : station) {
            base += module.getEnergyConsumption().getValue();
        }

        center.consumeEnergyForTick();
        int firstTick = center.getStationEnergyConsumed();
        System.out.println("Базовый расход: " + base + ", расход в DeepSpace: " + firstTick);

        if (firstTick > base)
            System.out.println("Множитель 1.5 применяется");
        else
            System.out.println("Ошибка: множитель не применился");

        center.consumeEnergyForTick();

        if (center.getStationEnergyConsumed() == 2 * firstTick)
            System.out.println("Расход считается от базы и не растёт с каждым тактом");
        else
            System.out.println("Ошибка: расход на втором такте изменился");

        for (long tick = 1; tick <= 3; tick++) {
            System.out.println("Такт времени: " + tick);
            center.applyEnvironment(tick);
        }

        if (center.getDamageEvents() == 3)
            System.out.println("Урон на 3-м такте: центр получил 3 уведомления Damaged");
        else
            System.out.println("Ошибка: уведомлений Damaged " + center.getDamageEvents() + ", ожидалось 3");

        System.out.println("Суммарный урон по данным центра: " + center.getTotalDamage());
    }

    // Сценарий 3: SolarStorm
    public void thirdScript() {
        System.out.println("\n===== Сценарий 3: SolarStorm =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        Module energy = factory.createEnergyModule();
        center.add(energy);
        energy.addEnergy(20);

        int durabilityBefore = energy.getDurability().getValue();
        int energyBefore = energy.getEnergyReserve();

        center.interact(new SolarStorm(4), energy);

        System.out.println("Прочность: " + durabilityBefore + " -> " + energy.getDurability().getValue());
        System.out.println("Энергия модуля: " + energyBefore + " -> " + energy.getEnergyReserve());

        if (energy.getDurability().getValue() < durabilityBefore)
            System.out.println("SolarStorm повредил модуль");
        else
            System.out.println("Ошибка: прочность не изменилась");

        if (energy.getEnergyReserve() == energyBefore - 4)
            System.out.println("Энергетическая стратегия сняла энергию модуля");
        else
            System.out.println("Ошибка: энергия модуля изменилась неверно");

        if (center.getDamageEvents() == 1)
            System.out.println("Центр получил уведомление о повреждении");
        else
            System.out.println("Ошибка: уведомлений о повреждении " + center.getDamageEvents());
    }

    // Сценарий 4: CargoContainer
    public void fourthScript() {
        System.out.println("\n===== Сценарий 4: CargoContainer =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        Module module = factory.createEnergyModule();
        center.add(module);

        System.out.println("Энергия станции до доставки: " + station.getEnergyReserve());

        center.interact(new CargoContainer(75), module);

        System.out.println("Энергия станции после доставки: " + station.getEnergyReserve());

        if (station.getEnergyReserve() == 75)
            System.out.println("Ресурсы добавлены на станцию");
        else
            System.out.println("Ошибка: ресурсы не добавлены");
    }

    // Стратегия: разное воздействие на разные категории модулей
    public void strategyTest() {
        System.out.println("\n===== Проверка Strategy =====");

        ModuleFactory factory = new StandardModuleFactory();

        Module residential = factory.createResidentialModule();
        Module energy = factory.createEnergyModule();
        Module research = factory.createResearchModule("BiologyLab");
        energy.addEnergy(10);

        int residentialDurability = residential.getDurability().getValue();
        int energyDurability = energy.getDurability().getValue();
        int researchDurability = research.getDurability().getValue();
        int researchEfficiency = research.getEfficiency();

        InteractionStrategies.forModule(residential, 4).apply(residential);
        InteractionStrategies.forModule(energy, 4).apply(energy);
        InteractionStrategies.forModule(research, 2).apply(research);

        if (residentialDurability - residential.getDurability().getValue() == 4)
            System.out.println("Жилой модуль: полный урон по прочности");
        else
            System.out.println("Ошибка: жилой модуль получил неверный урон");

        if (energyDurability - energy.getDurability().getValue() == 2 && energy.getEnergyReserve() == 6)
            System.out.println("Энергетический модуль: слабый урон и потеря энергии");
        else
            System.out.println("Ошибка: неверное воздействие на энергетический модуль");

        if (research.getEfficiency() == researchEfficiency - 2
                && researchDurability - research.getDurability().getValue() == 1)
            System.out.println("Исследовательский модуль: упала эффективность и небольшой урон");
        else
            System.out.println("Ошибка: неверное воздействие на исследовательский модуль");

        try {
            EnergyStrategy energyStrategy = new EnergyStrategy(1);
            energyStrategy.apply(residential);
            System.out.println("Ошибка: стратегия приняла модуль чужой категории");
        }
        catch (IllegalArgumentException exception) {
            System.out.println("Стратегия отвергла чужую категорию: " + exception.getMessage());
        }
    }

    // Observer: однократный учёт гибели, отложенное удаление, отписка
    public void observerTest() {
        System.out.println("\n===== Проверка Observer =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        Module residential = factory.createResidentialModule();
        Module energy = factory.createEnergyModule();
        Module research = factory.createResearchModule("BiologyLab");

        center.add(residential);
        center.add(energy);
        center.add(research);

        int expectedDamage = residential.getDurability().getValue()
                + energy.getDurability().getValue()
                + research.getDurability().getValue();

        center.interact(new MeteorShower(100), residential);

        if (center.getDestroyedModuleIds().size() == 3)
            System.out.println("Гибель каждого модуля учтена один раз");
        else
            System.out.println("Ошибка: учтено уничтоженных модулей " + center.getDestroyedModuleIds().size());

        if (station.getStationSize() == 0)
            System.out.println("Уничтоженные модули удалены со станции после обхода");
        else
            System.out.println("Ошибка: на станции осталось модулей " + station.getStationSize());

        if (center.getTotalDamage() == expectedDamage)
            System.out.println("Урон учтён без двойного счёта: " + center.getTotalDamage());
        else
            System.out.println("Ошибка: урон " + center.getTotalDamage() + ", ожидалось " + expectedDamage);

        int activationsBefore = center.getActivations();
        residential.setState(ModuleState.OFF);
        residential.activate();

        if (center.getActivations() == activationsBefore)
            System.out.println("Центр отписан от удалённого модуля и событий не получает");
        else
            System.out.println("Ошибка: центр всё ещё получает события удалённого модуля");
    }

    // Proxy: поведение в разных окружениях
    public void proxyTest() {
        System.out.println("\n===== Проверка EnvironmentProxy =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        Module research = factory.createResearchModule("BiologyLab");
        center.add(research);

        center.setEnvironment(new AsteroidField());

        if (!center.isActionAllowed(research, EnvironmentAction.RESEARCH))
            System.out.println("AsteroidField блокирует исследования");
        else
            System.out.println("Ошибка: исследования в AsteroidField разрешены");

        if (center.isActionAllowed(research, EnvironmentAction.REPAIR))
            System.out.println("AsteroidField не блокирует ремонт");
        else
            System.out.println("Ошибка: ремонт в AsteroidField запрещён");

        if (!center.conductResearch(research, 2))
            System.out.println("conductResearch отклонён прокси");
        else
            System.out.println("Ошибка: исследование прошло в AsteroidField");

        int durabilityBefore = research.getDurability().getValue();
        center.applyEnvironment(1);

        if (research.getDurability().getValue() < durabilityBefore)
            System.out.println("AsteroidField снижает прочность: " + durabilityBefore
                    + " -> " + research.getDurability().getValue());
        else
            System.out.println("Ошибка: прочность в AsteroidField не снизилась");

        center.setEnvironment(new EarthOrbit());

        if (center.conductResearch(research, 2))
            System.out.println("В EarthOrbit исследование разрешено");
        else
            System.out.println("Ошибка: исследование в EarthOrbit запрещено");

        EnvironmentProxy environmentProxy = new EnvironmentProxy(new EarthOrbit());

        if (environmentProxy.getConsumptionMultiplier(research) == 1.0)
            System.out.println("EarthOrbit: нейтральный множитель 1.0");
        else
            System.out.println("Ошибка: множитель EarthOrbit не равен 1.0");
    }

    // Операции центра: передача энергии, исследование, ремонт
    public void operationsTest() {
        System.out.println("\n===== Проверка операций центра =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        Module source = factory.createEnergyModule();
        Module target = factory.createEnergyModule();
        center.add(source);
        center.add(target);
        center.setEnvironment(new EarthOrbit());

        source.addEnergy(50);
        center.transferEnergy(source, target, 20);

        System.out.println("Энергия источника: " + source.getEnergyReserve()
                + ", получателя: " + target.getEnergyReserve());

        if (source.getEnergyReserve() == 30 && target.getEnergyReserve() == 20)
            System.out.println("Передача энергии работает");
        else
            System.out.println("Ошибка: передача энергии неверна");

        source.takeDamage(3);
        int damaged = source.getDurability().getValue();

        if (center.repairModule(source, 2) && source.getDurability().getValue() == damaged + 2)
            System.out.println("Ремонт восстановил прочность: " + damaged + " -> " + source.getDurability().getValue());
        else
            System.out.println("Ошибка: ремонт не сработал");
    }

    // Внешние объекты: проверка аргументов
    public void externalObjectsTest() {
        System.out.println("\n===== Проверка внешних объектов =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        Module module = factory.createResearchModule("BiologyLab");
        center.add(module);

        int before = module.getEfficiency();
        new SpaceAnomaly(3).interact(center, module);

        if (module.getEfficiency() == before + 3)
            System.out.println("SpaceAnomaly изменила эффективность: " + before + " -> " + module.getEfficiency());
        else
            System.out.println("Ошибка: эффективность изменилась неверно");

        try {
            CargoContainer cargoContainer = new CargoContainer(-1);
            System.out.println("Ошибка: отрицательная сила принята");
        }
        catch (IllegalArgumentException exception) {
            System.out.println("Отрицательная сила отклонена: " + exception.getMessage());
        }

        try {
            SolarStorm solarStorm = new SolarStorm(1);
            solarStorm.interact(center, null);
            System.out.println("Ошибка: null вместо модуля принят");
        }
        catch (RuntimeException exception) {
            System.out.println("null вместо модуля отклонён");
        }
    }

    // Обход и копирование
    public void iteratorTest() {
        System.out.println("\n===== Проверка итераторов и копирования =====");

        Station empty = new Station(5);

        if (!empty.iterator().hasNext())
            System.out.println("Пустая станция: обход ничего не возвращает");
        else
            System.out.println("Ошибка: пустая станция вернула элемент");

        Station station = new Station(5);
        ModuleFactory factory = new StandardModuleFactory();

        station.addModule(factory.createEnergyModule());
        station.addModule(factory.createResearchModule("BiologyLab"));

        Iterator<Module> first = station.iterator();
        Iterator<Module> second = station.iterator();

        Module a = first.next();
        Module b = first.next();
        Module c = second.next();

        if (a != b && a == c && !first.hasNext() && second.hasNext())
            System.out.println("Два обхода продвигаются независимо");
        else
            System.out.println("Ошибка: обходы зависят друг от друга");

        Station copy = new Station(station);
        Module original = station.iterator().next();
        Module copied = copy.iterator().next();
        copied.deactivate();

        if (original != copied && original.getState() != copied.getState())
            System.out.println("Копия станции не делит изменяемое состояние с оригиналом");
        else
            System.out.println("Ошибка: копия делит состояние с оригиналом");
    }

    // Удаление модулей во время обхода
    public void safeRemovalTest() {
        System.out.println("\n===== Проверка безопасного удаления =====");

        Station station = new Station(5);
        CommandCenter center = new CommandCenter(station);
        ModuleFactory factory = new StandardModuleFactory();

        center.add(factory.createResidentialModule());
        center.add(factory.createEnergyModule());
        center.add(factory.createResearchModule("BiologyLab"));

        int visited = 0;

        for (Module module : station) {
            center.remove(module);
            visited++;
        }

        if (visited == 3 && station.getStationSize() == 0)
            System.out.println("Удаление во время обхода не пропустило элементы");
        else
            System.out.println("Ошибка: обойдено " + visited + ", осталось " + station.getStationSize());
    }

    // Ограничение вместимости станции
    public void capacityTest() {
        System.out.println("\n===== Проверка вместимости =====");

        Station station = new Station(2);
        ModuleFactory factory = new StandardModuleFactory();

        station.addModule(factory.createEnergyModule());
        station.addModule(factory.createResearchModule("BiologyLab"));

        try {
            station.addModule(factory.createResidentialModule());
            System.out.println("Ошибка: вместимость не ограничена");
        }
        catch (IllegalArgumentException exception) {
            System.out.println("Ограничение вместимости работает: " + exception.getMessage());
        }
    }

    public static void main(String[] args) {
        Test test = new Test();

        test.firstScript();
        test.secondScript();
        test.thirdScript();
        test.fourthScript();

        test.strategyTest();
        test.observerTest();
        test.proxyTest();
        test.operationsTest();
        test.externalObjectsTest();
        test.iteratorTest();
        test.safeRemovalTest();
        test.capacityTest();
    }
}
