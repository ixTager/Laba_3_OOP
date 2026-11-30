package facade;

import command.CommandReceiver;
import mediator.StationMediator;
import module.Module;

public class StationFacade implements CommandReceiver {

    private final StationMediator mediator;

    public StationFacade(StationMediator mediator) {
        if (mediator == null)
            throw new IllegalArgumentException("Mediator cannot be null");

        this.mediator = mediator;
    }

    public void activateModule(int moduleId) {
        mediator.activateModule(moduleId);
    }

    public void deactivateModule(int moduleId) {
        mediator.deactivateModule(moduleId);
    }

    public void moveModule(int fromIndex, int toIndex) {
        mediator.moveModule(fromIndex, toIndex);
    }

    public boolean repairModule(int moduleId, int amount) {
        return mediator.repairModule(moduleId, amount);
    }

    public boolean distributeEnergy(int moduleId, int amount) {
        return mediator.distributeEnergy(moduleId, amount);
    }

    public void transferEnergy(int fromModuleId, int toModuleId, int amount) {
        mediator.transferEnergy(fromModuleId, toModuleId, amount);
    }

    public boolean startResearch(int moduleId, int efficiencyBonus) {
        return mediator.conductResearch(moduleId, efficiencyBonus);
    }

    public Module buildModule(String type, String name) {
        return mediator.buildModule(type, name);
    }

    public String getStatus(Integer moduleId) {
        return mediator.getStatus(moduleId);
    }

    public void applyEnvironment(long tick) {
        mediator.applyEnvironment(tick);
    }

    public void consumeEnergyForTick() {
        mediator.consumeEnergyForTick();
    }
}
