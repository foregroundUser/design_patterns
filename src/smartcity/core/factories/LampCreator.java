package smartcity.core.factories;

import smartcity.modules.lighting.Lamp;

/**
 * Pattern: Factory Method (Concrete Creator)
 * Purpose: Creates street lamps.
 */
public class LampCreator extends DeviceCreator<Lamp> {
    @Override
    protected Lamp createDevice(String id, String location) {
        return new Lamp(id, location);
    }

    @Override
    protected String idPrefix() {
        return "L";
    }
}
