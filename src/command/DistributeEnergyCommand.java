package command;

public class DistributeEnergyCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleId;
    private final int amount;

    public DistributeEnergyCommand(CommandReceiver commandReceiver, int moduleId, int amount) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleId = moduleId;
        this.amount = amount;
    }

    @Override
    public void execute() {
        commandReceiver.distributeEnergy(moduleId, amount);
    }
}
