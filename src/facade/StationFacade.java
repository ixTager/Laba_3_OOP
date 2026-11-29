package facade;

public interface StationFacade {
    void activateModule(int moduleId);
    void deactivateModule(int moduleId);
    void repairModule(int moduleId);
    void transferEnergy(int moduleId, int amount);
    void startResearch(int moduleId);
    void buildModule(String type, String name);
    String getStatus();
}
