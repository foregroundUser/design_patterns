package smartcity.core.adapters;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartcity.core.builders.TrafficLightBuilder;
import smartcity.modules.device.Device;
import smartcity.modules.energy.EnergyMonitor;
import smartcity.modules.lighting.Lamp;
import smartcity.modules.security.Camera;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdapterTest {
    private EnergyMonitor monitor;

    @BeforeEach
    void setUp() {
        monitor = new EnergyMeterAdapter(new ThirdPartyPowerMeter());
    }

    private static Lamp lampOn(int brightness) {
        Lamp lamp = new Lamp("L", "Test");
        lamp.turnOn();
        lamp.setBrightness(brightness);
        return lamp;
    }

    @Test
    void adapterIsUsedThroughCityInterface() {
        assertInstanceOf(EnergyMonitor.class, new EnergyMeterAdapter(new ThirdPartyPowerMeter()));
    }

    @Test
    void convertsVendorWattsToKwh() {
        double kwh = monitor.getHourlyConsumptionKwh(List.of(lampOn(100), lampOn(100)));

        assertEquals(0.2, kwh, 1e-9);
    }

    @Test
    void ignoresDevicesThatAreOff() {
        Lamp off = new Lamp("L", "Test");

        double kwh = monitor.getHourlyConsumptionKwh(List.of(lampOn(100), off));

        assertEquals(0.1, kwh, 1e-9);
    }

    @Test
    void takesBrightnessIntoAccount() {
        assertEquals(0.05, monitor.getHourlyConsumptionKwh(List.of(lampOn(50))), 1e-9);
    }

    @Test
    void worksWithDifferentDeviceTypes() {
        Camera camera = new Camera("C", "Test");
        camera.activate();
        List<Device> devices = List.of(
                lampOn(100),
                camera,
                new TrafficLightBuilder("T").location("Test").build());

        assertEquals(0.17, monitor.getHourlyConsumptionKwh(devices), 1e-9);
    }

    @Test
    void emptyListGivesZero() {
        assertEquals(0.0, monitor.getHourlyConsumptionKwh(List.of()));
    }
}
