package smartcity.modules.lighting;

import smartcity.modules.device.Device;

import java.util.List;

/**
 * Pattern: Composite (Leaf)
 * Purpose: The smallest lighting element. It has no children and executes commands itself.
 */
public class Lamp implements LightingComponent, Device {
    public static final double MAX_POWER_WATTS = 100;

    private final String id;
    private final String location;
    private boolean on;
    private int brightness = 100;

    public Lamp(String id, String location) {
        this.id = id;
        this.location = location;
    }

    @Override
    public String getName() {
        return id;
    }

    @Override
    public void turnOn() {
        on = true;
    }

    @Override
    public void turnOff() {
        on = false;
    }

    @Override
    public void setBrightness(int percent) {
        if (percent < 0 || percent > 100) {
            throw new IllegalArgumentException("Yorqinlik 0 dan 100 gacha bo'lishi kerak: " + percent);
        }
        brightness = percent;
    }

    public int getBrightness() {
        return brightness;
    }

    @Override
    public List<Lamp> getLamps() {
        return List.of(this);
    }

    @Override
    public void render(StringBuilder out, String indent) {
        out.append(indent).append("- ").append(id)
                .append(on ? " [ON, " + brightness + "%]" : " [OFF]")
                .append('\n');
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
        return on;
    }

    @Override
    public double getPowerWatts() {
        return on ? MAX_POWER_WATTS * brightness / 100.0 : 0;
    }
}
