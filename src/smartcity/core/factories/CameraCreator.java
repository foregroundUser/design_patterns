package smartcity.core.factories;

import smartcity.modules.security.Camera;

/**
 * Pattern: Factory Method (Concrete Creator)
 * Purpose: Creates security cameras.
 */
public class CameraCreator extends DeviceCreator<Camera> {
    @Override
    protected Camera createDevice(String id, String location) {
        return new Camera(id, location);
    }

    @Override
    protected String idPrefix() {
        return "C";
    }
}
