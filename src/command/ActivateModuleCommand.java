package command;

public class ActivateModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleId;

    public ActivateModuleCommand(CommandReceiver commandReceiver, int moduleId) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleId = moduleId;
    }

    @Override
    public void execute() {
        commandReceiver.activateModule(moduleId);
        System.out.println("Активирован модуль с ID " + moduleId);
    }
}
