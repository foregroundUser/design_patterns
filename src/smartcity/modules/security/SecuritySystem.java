package smartcity.modules.security;

import java.util.ArrayList;
import java.util.List;

public class SecuritySystem {
    private final List<Camera> cameras = new ArrayList<>();
    private boolean alarmOn;

    public void addCamera(Camera camera) {
        cameras.add(camera);
    }

    public List<Camera> getCameras() {
        return List.copyOf(cameras);
    }

    public void activateCameras() {
        cameras.forEach(Camera::activate);
    }

    public void deactivateCameras() {
        cameras.forEach(Camera::deactivate);
    }

    public long countActiveCameras() {
        return cameras.stream().filter(Camera::isOn).count();
    }

    public void triggerAlarm() {
        alarmOn = true;
    }

    public void clearAlarm() {
        alarmOn = false;
    }

    public boolean isAlarmOn() {
        return alarmOn;
    }

    public String render() {
        StringBuilder out = new StringBuilder();
        cameras.forEach(camera -> out.append(String.format("%-4s | %-24s | %s%n",
                camera.getId(), camera.getLocation(), camera.isOn() ? "faol" : "o'chiq")));
        out.append("Signalizatsiya: ").append(alarmOn ? "YOQILGAN 🚨" : "o'chiq").append('\n');
        return out.toString();
    }
}
