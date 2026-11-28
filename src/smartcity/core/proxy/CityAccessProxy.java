package smartcity.core.proxy;

import smartcity.core.CityMode;
import smartcity.core.CityOperations;
import smartcity.core.auth.Permission;
import smartcity.core.auth.User;
import smartcity.core.singleton.EventLog;
import smartcity.modules.transport.TrafficMode;

import java.util.List;

/**
 * Pattern: Proxy (Protection Proxy)
 * Purpose: Stands in front of the CityController and checks the user's role (RBAC)
 * before every operation, and records each action in the EventLog.
 * The controller itself knows nothing about users or permissions.
 */
public class CityAccessProxy implements CityOperations {
    private final CityOperations target;
    private final User user;
    private final EventLog log = EventLog.getInstance();

    public CityAccessProxy(CityOperations target, User user) {
        this.target = target;
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    private void require(Permission permission, String action) {
        if (!user.getRole().has(permission)) {
            log.record(user.getUsername(), action, false);
            throw new AccessDeniedException(user, permission);
        }
    }

    private void perform(Permission permission, String action, Runnable operation) {
        require(permission, action);
        operation.run();
        log.record(user.getUsername(), action, true);
    }

    @Override
    public CityMode getMode() {
        require(Permission.VIEW_STATUS, "VIEW_MODE");
        return target.getMode();
    }

    @Override
    public String getStatus() {
        require(Permission.VIEW_STATUS, "VIEW_STATUS");
        return target.getStatus();
    }

    @Override
    public List<String> getDistrictNames() {
        require(Permission.VIEW_STATUS, "VIEW_DISTRICTS");
        return target.getDistrictNames();
    }

    @Override
    public String getLightingReport() {
        require(Permission.VIEW_STATUS, "VIEW_LIGHTING");
        return target.getLightingReport();
    }

    @Override
    public String getTrafficReport() {
        require(Permission.VIEW_STATUS, "VIEW_TRAFFIC");
        return target.getTrafficReport();
    }

    @Override
    public String getSecurityReport() {
        require(Permission.CONTROL_SECURITY, "VIEW_SECURITY");
        return target.getSecurityReport();
    }

    @Override
    public String getEnergyReport() {
        require(Permission.VIEW_ENERGY, "VIEW_ENERGY");
        return target.getEnergyReport();
    }

    @Override
    public List<String> getEventLog() {
        require(Permission.VIEW_LOGS, "VIEW_LOGS");
        return target.getEventLog();
    }

    @Override
    public void dayMode() {
        perform(Permission.CHANGE_MODE, "DAY_MODE", target::dayMode);
    }

    @Override
    public void nightMode() {
        perform(Permission.CHANGE_MODE, "NIGHT_MODE", target::nightMode);
    }

    @Override
    public void ecoMode() {
        perform(Permission.CHANGE_MODE, "ECO_MODE", target::ecoMode);
    }

    @Override
    public void emergencyMode() {
        perform(Permission.EMERGENCY, "EMERGENCY_MODE", target::emergencyMode);
    }

    @Override
    public void turnOnDistrict(String name) {
        perform(Permission.CONTROL_LIGHTING, "DISTRICT_ON " + name, () -> target.turnOnDistrict(name));
    }

    @Override
    public void turnOffDistrict(String name) {
        perform(Permission.CONTROL_LIGHTING, "DISTRICT_OFF " + name, () -> target.turnOffDistrict(name));
    }

    @Override
    public void setBrightness(int percent) {
        perform(Permission.CONTROL_LIGHTING, "BRIGHTNESS " + percent + "%", () -> target.setBrightness(percent));
    }

    @Override
    public void setTrafficMode(TrafficMode mode) {
        perform(Permission.CONTROL_TRAFFIC, "TRAFFIC " + mode, () -> target.setTrafficMode(mode));
    }

    @Override
    public void activateCameras() {
        perform(Permission.CONTROL_SECURITY, "CAMERAS_ON", target::activateCameras);
    }

    @Override
    public void deactivateCameras() {
        perform(Permission.CONTROL_SECURITY, "CAMERAS_OFF", target::deactivateCameras);
    }

    @Override
    public void triggerAlarm() {
        perform(Permission.EMERGENCY, "ALARM_ON", target::triggerAlarm);
    }

    @Override
    public void clearAlarm() {
        perform(Permission.EMERGENCY, "ALARM_OFF", target::clearAlarm);
    }
}
