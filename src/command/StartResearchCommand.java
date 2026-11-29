package command;

public class StartResearchCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleId;
    private final int efficiencyBonus;

    public StartResearchCommand(CommandReceiver commandReceiver, int moduleId, int efficiencyBonus) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (efficiencyBonus <= 0)
            throw new IllegalArgumentException("efficiencyBonus cannot be negative");

        this.commandReceiver = commandReceiver;
        this.moduleId = moduleId;
        this.efficiencyBonus = efficiencyBonus;
    }

    @Override
    public void execute() {
        commandReceiver.startResearch(moduleId, efficiencyBonus);
    }
}
