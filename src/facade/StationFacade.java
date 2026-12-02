package facade;

import command.Command;
import command.CommandReceiver;
import handler.*;
import mediator.StationMediator;
import module.Module;

public class StationFacade implements CommandReceiver {
    private final StationMediator mediator;
    private final Handler chain;

    public StationFacade(StationMediator mediator) {
        if (mediator == null)
            throw new IllegalArgumentException("Mediator cannot be null");

        this.mediator = mediator;
        this.chain = buildChain();
    }

    private Handler buildChain() {
        Handler first = new ActivateHandler(this);

        first.setNext(new DeactivateHandler(this))
                .setNext(new MoveHandler(this))
                .setNext(new RepairHandler(this))
                .setNext(new EnergyHandler(this))
                .setNext(new ResearchHandler(this))
                .setNext(new BuildHandler(this))
                .setNext(new StatusHandler(this))
                .setNext(new HelpHandler());

        return first;
    }

    public void processInput(String input) {
        if (input == null || input.isBlank())
            throw new IllegalArgumentException("Empty command. Type 'help' for the list of commands");

        Command command = chain.handle(input);
        command.execute();
    }

    public void activateModule(int moduleId) {
        mediator.activateModule(moduleId);
    }

    public void deactivateModule(int moduleId) {
        mediator.deactivateModule(moduleId);
    }

    public boolean requestEnergy(int moduleIndex, int amount) {
        return mediator.requestEnergy(moduleIndex, amount);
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
