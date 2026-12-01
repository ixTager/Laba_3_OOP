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
        if (!commandReceiver.repairModule(moduleId, amount))
            System.out.println("Ремонт не выполнен: модуль c ID" + moduleId
                    + " не повреждён или действие запрещено окружением");
    }
}
