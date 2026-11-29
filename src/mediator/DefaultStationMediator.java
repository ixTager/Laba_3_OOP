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
            throw new IllegalArgumentException(
                    "CommandCenter must use the same Station"
            );

        this.station = station;
        this.commandCenter = commandCenter;
        this.moduleFactory = moduleFactory;
    }

    @Override
    public Module findModule(int moduleId) {
        Module module = station.findById(moduleId);

        if (module == null)
            throw new IllegalArgumentException("Module not found: " + moduleId);

        return module;
    }

    @Override
    public void activateModule(int moduleId) {
        findModule(moduleId).activate();
    }

    @Override
    public void deactivateModule(int moduleId) {
        findModule(moduleId).deactivate();
    }

    @Override
    public void moveModule(int fromIndex, int toIndex) {
        station.moveModule(fromIndex, toIndex);
    }

    @Override
    public boolean repairModule(int moduleId, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException(
                    "Repair amount must be positive"
            );

        return commandCenter.repairModule(findModule(moduleId), amount);
    }

    @Override
    public boolean distributeEnergy(int moduleId, int amount) {
        if (amount <= 0)
            throw new IllegalArgumentException(
                    "Energy amount must be positive"
            );

        Module target = findModule(moduleId);

        if (station.getEnergyReserve() < amount)
            return false;

        if (amount > target.getCapacity().getValue()
                - target.getEnergyReserve())
            return false;

        station.consumeEnergy(amount);

        try {
            target.addEnergy(amount);
            return true;
        } catch (RuntimeException exception) {
            station.addEnergy(amount);
            throw exception;
        }
    }

    @Override
    public void transferEnergy(
            int fromModuleId,
            int toModuleId,
            int amount
    ) {
        if (amount <= 0)
            throw new IllegalArgumentException(
                    "Energy amount must be positive"
            );

        Module source = findModule(fromModuleId);
        Module target = findModule(toModuleId);

        commandCenter.transferEnergy(source, target, amount);
    }

    @Override
    public boolean conductResearch(int moduleId, int efficiencyBonus) {
        if (efficiencyBonus <= 0)
            throw new IllegalArgumentException(
                    "Efficiency bonus must be positive"
            );

        return commandCenter.conductResearch(
                findModule(moduleId),
                efficiencyBonus
        );
    }

    @Override
    public Module buildModule(String type, String name) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException(
                    "Module type cannot be empty"
            );

        if (name == null || name.isBlank())
            throw new IllegalArgumentException(
                    "Module name cannot be empty"
            );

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
                throw new IllegalArgumentException(
                        "Unknown module type: " + type
                );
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
    public String getStatus(Integer moduleId) {
        if (moduleId != null)
            return findModule(moduleId).toString();

        StringBuilder result = new StringBuilder();

        result.append("Station status\n");
        result.append("Modules: ")
                .append(station.getStationSize())
                .append("\n");

        result.append("Energy reserve: ")
                .append(station.getEnergyReserve())
                .append("\n");

        for (Module module : station) {
            result.append(module).append("\n");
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
