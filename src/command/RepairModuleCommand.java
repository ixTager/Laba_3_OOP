package command;

public class RepairModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleId;
    private final int amount;

    public RepairModuleCommand(CommandReceiver commandReceiver, int moduleId, int amount) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        this.commandReceiver = commandReceiver;
        this.moduleId = moduleId;
        this.amount = amount;
    }


    @Override
    public void execute() {
        commandReceiver.repairModule(moduleId, amount);
    }
}
