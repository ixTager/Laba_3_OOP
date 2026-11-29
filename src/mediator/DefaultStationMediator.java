package mediator;

import command.CommandCenter;
import module.Module;
import module.fabric.ModuleFactory;
import station.Station;

import java.util.ArrayList;
import java.util.List;

public class DefaultStationMediator implements StationMediator {

    private final Station station;
    private final CommandCenter commandCenter;
    private final ModuleFactory moduleFactory;

    public DefaultStationMediator(
            Station station,
            CommandCenter commandCenter,
            ModuleFactory moduleFactory
    ) {
        if (station == null || commandCenter == null || moduleFactory == null) {
            throw new IllegalArgumentException(
                    "Mediator dependencies cannot be null"
            );
        }

        if (commandCenter.getStation() != station) {
            throw new IllegalArgumentException(
                    "CommandCenter must use the same Station"
            );
        }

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

    private Module requireStationModule(int moduleId) {
        return findModule(moduleId);
    }

    @Override
    public void activateModule(int moduleId) {
        Module module = requireStationModule(moduleId);
        module.activate();
    }

    @Override
    public void deactivateModule(int moduleId) {
        Module module = requireStationModule(moduleId);
        module.deactivate();
    }

    @Override
    public boolean repairModule(int moduleId, int amount) {
        Module module = requireStationModule(moduleId);

        return commandCenter.repairModule(module, amount);
    }

    @Override
    public boolean conductResearch(int moduleId, int efficiencyBonus) {
        Module module = requireStationModule(moduleId);

        return commandCenter.conductResearch(
                module,
                efficiencyBonus
        );
    }

    @Override
    public void transferEnergy(
            int sourceId,
            int targetId,
            int amount
    ) {
        Module source = requireStationModule(sourceId);
        Module target = requireStationModule(targetId);

        commandCenter.transferEnergy(source, target, amount);
    }

    @Override
    public Module buildModule(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException(
                    "Module category cannot be empty"
            );
        }

        Module module;

        switch (category.trim().toLowerCase()) {
            case "residential" ->
                    module = moduleFactory.createResidentialModule();

            case "energy" ->
                    module = moduleFactory.createEnergyModule();

            case "research" ->
                    module = moduleFactory.createResearchModule("biologyLab");

            default -> throw new IllegalArgumentException(
                    "Unknown module category: " + category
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
    public void applyEnvironment(long tick) {
        commandCenter.applyEnvironment(tick);
    }

    @Override
    public void consumeEnergyForTick() {
        commandCenter.consumeEnergyForTick();
    }
}
