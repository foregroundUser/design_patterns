package smartcity.modules.energy;

import smartcity.modules.device.Device;

import java.util.List;

/**
 * Pattern: Adapter (Target)
 * Purpose: The interface the city expects for energy measurement.
 * The external vendor meter is adapted to this interface in core.adapters.
 */
public interface EnergyMonitor {
    double getHourlyConsumptionKwh(List<? extends Device> devices);
}
