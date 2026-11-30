package handler;

import command.Command;
import command.CommandReceiver;
import command.StartResearchCommand;

public class ResearchHandler extends Handler {
    private static final int DEFAULT_EFFICIENCY_BONUS = 10;
    private final CommandReceiver commandReceiver;
    private final int moduleIndex;

    public ResearchHandler(CommandReceiver commandReceiver, int moduleIndex) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleIndex = moduleIndex;
    }

    @Override
    public Command handle(String input) {
        int moduleId;

        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("research"))
            return passToNext(input);

        if (parts.length != 2)
            throw new IllegalArgumentException("Usage: research <moduleId>");

        try {
            moduleId = Integer.parseInt(parts[1]);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Module ID must be an integer", e);
        }

        if (moduleId < 0)
            throw new IllegalArgumentException("Module ID cannot be negative");

        return new StartResearchCommand(commandReceiver, moduleIndex, DEFAULT_EFFICIENCY_BONUS);
    }
}