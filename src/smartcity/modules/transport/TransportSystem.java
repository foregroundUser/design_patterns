package smartcity.modules.transport;

import java.util.ArrayList;
import java.util.List;

public class TransportSystem {
    private final List<TrafficLight> trafficLights = new ArrayList<>();
    private TrafficMode mode = TrafficMode.NORMAL;

    public void addTrafficLight(TrafficLight trafficLight) {
        trafficLight.setMode(mode);
        trafficLights.add(trafficLight);
    }

    public List<TrafficLight> getTrafficLights() {
        return List.copyOf(trafficLights);
    }

    public TrafficMode getMode() {
        return mode;
    }

    public void setMode(TrafficMode mode) {
        this.mode = mode;
        trafficLights.forEach(light -> light.setMode(mode));
    }

    public String render() {
        StringBuilder out = new StringBuilder();
        trafficLights.forEach(light -> out.append(light.describe()).append('\n'));
        return out.toString();
    }
}
