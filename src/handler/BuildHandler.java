package handler;

import command.BuildModuleCommand;
import command.Command;
import command.CommandReceiver;

public class BuildHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public BuildHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+", 3);

        if (!parts[0].equalsIgnoreCase("build"))
            return passToNext(input);

        if (parts.length != 3)
            throw new IllegalArgumentException("Usage: build <type> <name>");

        String type = parts[1];
        String name = parts[2];

        return new BuildModuleCommand(commandReceiver, type, name);
    }
}