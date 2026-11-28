package designPatterns.behavioral.command.remote;

public class AcOnCommand implements Command {
    private final AirConditioner ac;

    public AcOnCommand(AirConditioner ac) {
        this.ac = ac;
    }

    @Override
    public void execute() {
        ac.turnOn();
    }

    @Override
    public void undo() {
        ac.turnOff();
    }
}
