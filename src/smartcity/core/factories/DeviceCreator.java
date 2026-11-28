package smartcity.core.factories;

import smartcity.modules.device.Device;

/**
 * Pattern: Factory Method (Creator)
 * Purpose: Defines how a device is registered (validation, unique id) while letting
 * subclasses decide which concrete device is created in createDevice().
 * Adding a new device type means adding a new creator, without changing existing code.
 */
public abstract class DeviceCreator<T extends Device> {
    private int createdCount;

    protected abstract T createDevice(String id, String location);

    protected abstract String idPrefix();

    public T create(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Qurilma joylashuvi bo'sh bo'lmasligi kerak");
        }
        createdCount++;
        return createDevice(idPrefix() + "-" + createdCount, location);
    }

    public int getCreatedCount() {
        return createdCount;
    }
}
