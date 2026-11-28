package designPatterns.behavioral.command.remote;

public class AcSetTemperatureCommand implements Command {
    private final AirConditioner ac;
    private final int temperature;
    private int previousTemperature;

    public AcSetTemperatureCommand(AirConditioner ac, int temperature) {
        this.ac = ac;
        this.temperature = temperature;
    }

    @Override
    public void execute() {
        previousTemperature = ac.getTemperature();
        ac.setTemperature(temperature);
    }

    @Override
    public void undo() {
        ac.setTemperature(previousTemperature);
    }
}
