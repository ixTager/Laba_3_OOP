package command;

public class HelpCommand implements Command {

    @Override
    public void execute() {
        System.out.println("Available commands:");
        System.out.println("activate <moduleId> - Activate module");
        System.out.println("deactivate <moduleId> - Deactivate module");
        System.out.println("move <fromIndex> <toIndex> - Move module");
        System.out.println("repair <moduleId> <amount> - Repair module");
        System.out.println("energy <moduleId> <percent> - Distribute energy");
        System.out.println("research <moduleId> - Start research");
        System.out.println("build <type> <name> - Build module");
        System.out.println("status [moduleId] - Show status");
        System.out.println("help - Show available commands");
    }
}
