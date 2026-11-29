package mediator;

import java.util.List;
import module.Module;

public interface StationMediator {

    Module findModule(int moduleId);

    void activateModule(int moduleId);

    void deactivateModule(int moduleId);

    boolean repairModule(int moduleId, int amount);

    boolean conductResearch(int moduleId, int efficiencyBonus);

    void transferEnergy(int sourceId, int targetId, int amount);

    Module buildModule(String category);

    List<Module> getModules();

    void applyEnvironment(long tick);

    void consumeEnergyForTick();
}
