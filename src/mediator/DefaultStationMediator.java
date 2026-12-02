
package mediator;

import command.CommandCenter;
import module.Module;
import module.events.ModuleEvent;
import module.fabric.ModuleFactory;
import module.types.energyRelated.EnergyModule;
import station.Station;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DefaultStationMediator implements StationMediator {
    private final Station station;
    private final CommandCenter commandCenter;
    private final ModuleFactory moduleFactory;
    private int damageNotifications = 0;

    public DefaultStationMediator(Station station, CommandCenter commandCenter, ModuleFactory moduleFactory) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");
        if (commandCenter == null)
            throw new IllegalArgumentException("CommandCenter cannot be null");
        if (moduleFactory == null)
            throw new IllegalArgumentException("ModuleFactory cannot be null");
        if (commandCenter.getStation() != station)
            throw new IllegalArgumentException("CommandCenter must use the same Station");

        this.station = station;
        this.commandCenter = commandCenter;
        this.moduleFactory = moduleFactory;

        for (Module module : station) {
            module.subscribe(this);
        }
    }

    private String printModuleStat(Module module, int index) {
        return
                "Index: " + index
                + ", ID: " + module.getId()
                + ", Type: " + module.getType()
                + ", Name: " + module.getName()
                + ", State: " + module.getState()
                + ", Efficiency: " + module.getEfficiency()
                + ", Durability: " + module.getDurability().getValue()
                + ", Energy: " + module.getEnergyReserve()
                + "/" + module.getCapacity().getValue();
    }

    private void handleDamage(ModuleEvent event) {
        Module module = station.findById(event.getModuleId());

        if (module == null) return;

        damageNotifications++;

        System.out.println("Повреждение модуля #" + module.getId()
                + ": -" + event.getAmount()
                + ", прочность " + module.getDurability().getValue()
                + "/" + module.getDurability().getMaxDurability());

        if (module instanceof EnergyModule || module.getDurability().getValue() == 0) return;

        int capacity = module.getCapacity().getValue();
        int free = capacity - module.getEnergyReserve();
        int amount = Math.min(Math.max(1, capacity / 4), free);

        if (amount > 0)
            supplyEnergy(module, amount);
    }

    private void handleDestroyed(ModuleEvent event) {
        if (event == null)
            throw new IllegalArgumentException("Event cannot be null");

        Module module = station.findById(event.getModuleId());

        System.out.println("Модуль #" + event.getModuleId() + " уничтожен");

        if (module != null) module.unsubscribe(this);
    }

    private boolean supplyEnergy(Module target, int amount) {
        if (target == null)
            throw new IllegalArgumentException("Target cannot be null");
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        int free = target.getCapacity().getValue() - target.getEnergyReserve();

        if (amount > free) {
            System.out.println("Модуль #" + target.getId()
                    + " не может принять " + amount + " энергии (свободно " + free + ")");
            return false;
        }

        for (Module source : station) {
            if (source == target || !(source instanceof EnergyModule)) continue;
            if (source.getEnergyReserve() < amount) continue;

            commandCenter.transferEnergy(source, target, amount);

            System.out.println("Модуль #" + target.getId()
                    + " получил " + amount + " энергии от модуля #" + source.getId());
            return true;
        }

        if (station.getEnergyReserve() >= amount) {
            station.consumeEnergy(amount);
            target.addEnergy(amount);

            System.out.println("Модуль #" + target.getId()
                    + " получил " + amount + " энергии из резерва станции");
            return true;
        }

        System.out.println("Нет доступной энергии для модуля #" + target.getId());
        return false;
    }

    @Override
    public Module findModule(int moduleIndex) {
        List<Module> modules = getModules();

        if (moduleIndex < 0 || moduleIndex >= modules.size())
            throw new IllegalArgumentException("Invalid module index: " + moduleIndex);

        return modules.get(moduleIndex);
    }

    @Override
    public void activateModule(int moduleIndex) {
        findModule(moduleIndex).activate();
    }

    @Override
    public void deactivateModule(int moduleIndex) {
        findModule(moduleIndex).deactivate();
    }

    @Override
    public void moveModule(int fromIndex, int toIndex) {
        station.moveModule(fromIndex, toIndex);
    }

    @Override
    public boolean repairModule(int moduleIndex, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Repair amount must be positive");

        return commandCenter.repairModule(findModule(moduleIndex), amount);
    }

    @Override
    public boolean distributeEnergy(int moduleIndex, int percent) {
        if (percent < 1 || percent > 100)
            throw new IllegalArgumentException("Percent must be between 1 and 100");

        Module target = findModule(moduleIndex);

        int capacity = target.getCapacity().getValue();

        int amount = (int) ((long) capacity * percent / 100);

        if (amount <= 0) return false;

        if (station.getEnergyReserve() < amount) return false;

        int freeCapacity = capacity - target.getEnergyReserve();

        if (amount > freeCapacity) return false;

        station.consumeEnergy(amount);
        target.addEnergy(amount);
        return true;
    }

    @Override
    public void transferEnergy(int fromModuleIndex, int toModuleIndex, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Energy amount must be positive");

        Module source = findModule(fromModuleIndex);
        Module target = findModule(toModuleIndex);

        commandCenter.transferEnergy(source, target, amount);
    }

    @Override
    public boolean requestEnergy(int moduleIndex, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Energy amount must be positive");

        return supplyEnergy(findModule(moduleIndex), amount);
    }

    @Override
    public boolean conductResearch(int moduleIndex, int efficiencyBonus) {
        if (efficiencyBonus <= 0)
            throw new IllegalArgumentException("Efficiency bonus must be positive");

        return commandCenter.conductResearch(findModule(moduleIndex), efficiencyBonus);
    }

    @Override
    public Module buildModule(String type, String name) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Module type cannot be empty");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Module name cannot be empty");

        String templateString = type.trim().toLowerCase();

        Module module;

        switch (templateString) {
            case "crew":
            case "residential":
                module = moduleFactory.createResidentialModule();
                break;

            case "solar":
            case "energy":
                module = moduleFactory.createEnergyModule();
                break;

            case "biology":
            case "research":
                module = moduleFactory.createResearchModule("biologyLab");
                break;

            default:
                throw new IllegalArgumentException("Unknown module type: " + type);
        }

        module.setName(name);
        commandCenter.add(module);
        module.subscribe(this);
        return module;
    }

    @Override
    public List<Module> getModules() {
        List<Module> result = new ArrayList<>();

        for (Module module : station) {
            result.add(module);
        }

        return List.copyOf(result);
    }

    @Override
    public String getStatus(Integer moduleIndex) {
        int index = 0;

        if (moduleIndex != null)
            return printModuleStat(findModule(moduleIndex), moduleIndex);

        StringBuilder result = new StringBuilder();

        result.append("Station status\n");
        result.append("Modules: ").append(station.getStationSize()).append("\n");

        result.append("Energy reserve: ").append(station.getEnergyReserve()).append("\n");

        int oxygen = commandCenter.getOxygenLevel();
        result.append("Oxygen: ").append(oxygen < 0 ? "(no residential modules)" : oxygen + "%").append("\n");
        result.append("Safety: ").append(commandCenter.getSafetyLevel())
                .append("% (").append(commandCenter.getSafetyStatus()).append(")\n");

        for (Module module : station) {
            result.append(printModuleStat(module, index)).append("\n");
            index++;
        }

        return result.toString();
    }

    @Override
    public void applyEnvironment(long tick) {
        commandCenter.applyEnvironment(tick);
    }

    @Override
    public void consumeEnergyForTick() {
        commandCenter.consumeEnergyForTick();
    }

    @Override
    public int getDamageNotifications() {
        return damageNotifications;
    }

    @Override
    public void onModuleEvent(ModuleEvent event) {
        switch (event.getType()) {
            case DAMAGED -> handleDamage(event);
            case DESTROYED -> handleDestroyed(event);
            default -> { }
        }
    }
}
