package smartcity.modules.security;

import smartcity.modules.device.Device;

public class Camera implements Device {
    public static final double POWER_WATTS = 20;

    private final String id;
    private final String location;
    private boolean active;

    public Camera(String id, String location) {
        this.id = id;
        this.location = location;
    }

    public void activate() {
        active = true;
    }

    public void deactivate() {
        active = false;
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
        return active;
    }

    @Override
    public double getPowerWatts() {
        return active ? POWER_WATTS : 0;
    }
}
