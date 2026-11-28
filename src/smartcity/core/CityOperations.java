package smartcity.core;

import smartcity.modules.transport.TrafficMode;

import java.util.List;

public interface CityOperations {
    CityMode getMode();

    String getStatus();

    List<String> getDistrictNames();

    String getLightingReport();

    String getTrafficReport();

    String getSecurityReport();

    String getEnergyReport();

    List<String> getEventLog();

    void dayMode();

    void nightMode();

    void ecoMode();

    void emergencyMode();

    void turnOnDistrict(String name);

    void turnOffDistrict(String name);

    void setBrightness(int percent);

    void setTrafficMode(TrafficMode mode);

    void activateCameras();

    void deactivateCameras();

    void triggerAlarm();

    void clearAlarm();
}
