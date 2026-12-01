package command;

public class DeactivateModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleId;

    public DeactivateModuleCommand(CommandReceiver commandReceiver, int moduleId) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleId = moduleId;
    }

    @Override
    public void execute() {
        commandReceiver.deactivateModule(moduleId);
        System.out.println("Деактивирован модуль с ID " + moduleId);
    }
}
