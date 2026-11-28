package smartcity.core.adapters;

import smartcity.modules.device.Device;
import smartcity.modules.energy.EnergyMonitor;

import java.util.List;

/**
 * Pattern: Adapter
 * Purpose: Lets the city use the vendor ThirdPartyPowerMeter through its own EnergyMonitor interface.
 * Converts the city's list of devices into the raw watt array the vendor expects,
 * and converts the vendor's watts back into kWh.
 */
public class EnergyMeterAdapter implements EnergyMonitor {
    private final ThirdPartyPowerMeter meter;

    public EnergyMeterAdapter(ThirdPartyPowerMeter meter) {
        this.meter = meter;
    }

    @Override
    public double getHourlyConsumptionKwh(List<? extends Device> devices) {
        double[] loads = devices.stream()
                .filter(Device::isOn)
                .mapToDouble(Device::getPowerWatts)
                .toArray();
        return meter.measureTotalWatts(loads) / 1000.0;
    }
}
