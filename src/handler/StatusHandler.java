package handler;

import command.Command;
import command.CommandReceiver;

public class StatusHandler implements Command {
    private final CommandReceiver commandReceiver;
    private final Integer moduleId;


    public StatusHandler(CommandReceiver commandReceiver, Integer moduleId) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("commandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleId = moduleId;
    }

    @Override
    public void execute() {
        System.out.println(commandReceiver.getStatus(moduleId));
    }
}
