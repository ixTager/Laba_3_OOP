
package mediator;

import command.CommandCenter;
import module.Module;
import module.fabric.ModuleFactory;
import station.Station;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DefaultStationMediator implements StationMediator {
    private final Station station;
    private final CommandCenter commandCenter;
    private final ModuleFactory moduleFactory;

    public DefaultStationMediator(
            Station station,
            CommandCenter commandCenter,
            ModuleFactory moduleFactory
    ) {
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
    }

    private String formatModule(Module module, int index) {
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

        if (amount <= 0)
            return false;

        if (station.getEnergyReserve() < amount)
            return false;

        int freeCapacity = capacity - target.getEnergyReserve();

        if (amount > freeCapacity)
            return false;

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

        String normalizedType = type.trim().toLowerCase(Locale.ROOT);

        Module module;

        switch (normalizedType) {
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

        commandCenter.add(module);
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
        if (moduleIndex != null) {
            return formatModule(findModule(moduleIndex), moduleIndex);
        }

        StringBuilder result = new StringBuilder();

        result.append("Station status\n");
        result.append("Modules: ").append(station.getStationSize()).append("\n");

        result.append("Energy reserve: ").append(station.getEnergyReserve()).append("\n");

        int index = 0;

        for (Module module : station) {
            result.append(formatModule(module, index)).append("\n");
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
}
