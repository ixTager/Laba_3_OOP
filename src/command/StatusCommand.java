package command;

public class StatusCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final Integer moduleId;

    public StatusCommand(CommandReceiver commandReceiver, Integer moduleId) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleId = moduleId;
    }

    @Override
    public void execute() {
        System.out.println("Статус модуля с ID" + moduleId + " - " + commandReceiver.getStatus(moduleId));
    }
}
