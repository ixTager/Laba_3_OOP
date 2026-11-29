package facade;

import module.ModuleState;

public interface StationFacade {
    void activateModule();
    void deactivateModule();
    // void moveModule();
    void repairModule();
    void distributeModule();
    void startModule();
    void buildModule();
    ModuleState getStatus();
}
