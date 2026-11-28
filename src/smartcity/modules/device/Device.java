package smartcity.modules.device;

public interface Device {
    String getId();

    String getLocation();

    boolean isOn();

    double getPowerWatts();
}
