package designPatterns.behavioral.command.remote;

public class AirConditioner {
    private boolean on;
    private int temperature = 24;

    public void turnOn() {
        on = true;
        System.out.println("Konditsioner yoqildi, harorat: " + temperature + "°C");
    }

    public void turnOff() {
        on = false;
        System.out.println("Konditsioner o'chirildi");
    }

    public void setTemperature(int temperature) {
        this.temperature = temperature;
        System.out.println("Konditsioner harorati: " + temperature + "°C");
    }

    public int getTemperature() {
        return temperature;
    }

    public boolean isOn() {
        return on;
    }
}
