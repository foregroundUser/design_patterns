package designPatterns.behavioral.command.remote;

public class AcOffCommand implements Command {
    private final AirConditioner ac;

    public AcOffCommand(AirConditioner ac) {
        this.ac = ac;
    }

    @Override
    public void execute() {
        ac.turnOff();
    }

    @Override
    public void undo() {
        ac.turnOn();
    }
}
