package smartcity.modules.transport;

import smartcity.modules.device.Device;

public class TrafficLight implements Device {
    public static final double POWER_WATTS = 50;

    private final String id;
    private final String location;
    private final int redSeconds;
    private final int greenSeconds;
    private final int yellowSeconds;
    private final boolean pedestrianButton;
    private TrafficMode mode = TrafficMode.NORMAL;

    public TrafficLight(String id, String location, int redSeconds, int greenSeconds,
                        int yellowSeconds, boolean pedestrianButton) {
        this.id = id;
        this.location = location;
        this.redSeconds = redSeconds;
        this.greenSeconds = greenSeconds;
        this.yellowSeconds = yellowSeconds;
        this.pedestrianButton = pedestrianButton;
    }

    public int getRedSeconds() {
        return redSeconds;
    }

    public int getGreenSeconds() {
        return greenSeconds;
    }

    public int getYellowSeconds() {
        return yellowSeconds;
    }

    public boolean hasPedestrianButton() {
        return pedestrianButton;
    }

    public TrafficMode getMode() {
        return mode;
    }

    public void setMode(TrafficMode mode) {
        this.mode = mode;
    }

    public String describe() {
        return String.format("%-4s | %-24s | %-16s | qizil %ds, yashil %ds, sariq %ds%s",
                id, location, mode.getTitle(), redSeconds, greenSeconds, yellowSeconds,
                pedestrianButton ? " | piyoda tugmasi" : "");
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getLocation() {
        return location;
    }

    @Override
    public boolean isOn() {
        return true;
    }

    @Override
    public double getPowerWatts() {
        return POWER_WATTS;
    }
}
