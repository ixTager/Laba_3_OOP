package command;

public class BuildModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final String category;

    public BuildModuleCommand(CommandReceiver commandReceiver, String category) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("commandReceiver cannot be null");
        if (category == null || category.isBlank())
            throw new IllegalArgumentException("Category cannot be blank or null");

        this.commandReceiver = commandReceiver;
        this.category = category;
    }

    @Override
    public void execute() {
        commandReceiver.buildModule(category);
    }
}
