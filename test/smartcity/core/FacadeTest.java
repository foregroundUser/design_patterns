package smartcity.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartcity.modules.lighting.Lamp;
import smartcity.modules.transport.TrafficMode;

import static org.junit.jupiter.api.Assertions.*;

class FacadeTest {
    private CityController city;

    @BeforeEach
    void setUp() {
        city = CityController.getInstance();
        city.reset();
    }

    private boolean allLamps(java.util.function.Predicate<Lamp> condition) {
        return city.lighting().getLamps().stream().allMatch(condition);
    }

    @Test
    void cityStartsInDayMode() {
        assertEquals(CityMode.DAY, city.getMode());
        assertEquals(0, city.lighting().countLampsOn());
        assertEquals(TrafficMode.NORMAL, city.transport().getMode());
        assertEquals(city.security().getCameras().size(), city.security().countActiveCameras());
    }

    @Test
    void nightModeCoordinatesAllSubsystems() {
        city.nightMode();

        assertEquals(CityMode.NIGHT, city.getMode());
        assertTrue(allLamps(lamp -> lamp.isOn() && lamp.getBrightness() == 100));
        assertEquals(TrafficMode.BLINKING_YELLOW, city.transport().getMode());
        assertEquals(city.security().getCameras().size(), city.security().countActiveCameras());
    }

    @Test
    void ecoModeDimsLightsAndEnablesSaving() {
        city.ecoMode();

        assertTrue(allLamps(lamp -> lamp.isOn() && lamp.getBrightness() == 50));
        assertTrue(city.energy().isEcoMode());
        assertEquals(TrafficMode.NORMAL, city.transport().getMode());
    }

    @Test
    void ecoModeUsesLessEnergyThanNightMode() {
        city.nightMode();
        double night = city.currentConsumptionKwh();

        city.ecoMode();
        double eco = city.currentConsumptionKwh();

        assertTrue(eco < night);
    }

    @Test
    void emergencyModeStopsTrafficAndRaisesAlarm() {
        city.emergencyMode();

        assertEquals(TrafficMode.ALL_RED, city.transport().getMode());
        assertTrue(city.security().isAlarmOn());
        assertTrue(allLamps(Lamp::isOn));
    }

    @Test
    void dayModeAfterEmergencyRestoresCity() {
        city.emergencyMode();

        city.dayMode();

        assertEquals(0, city.lighting().countLampsOn());
        assertFalse(city.security().isAlarmOn());
        assertEquals(TrafficMode.NORMAL, city.transport().getMode());
    }

    @Test
    void turningOnDistrictAffectsOnlyThatDistrict() {
        city.turnOnDistrict("Chilonzor");

        assertTrue(city.lighting().findDistrict("Chilonzor").orElseThrow()
                .getLamps().stream().allMatch(Lamp::isOn));
        assertTrue(city.lighting().findDistrict("Yunusobod").orElseThrow()
                .getLamps().stream().noneMatch(Lamp::isOn));
    }

    @Test
    void unknownDistrictIsReported() {
        assertThrows(IllegalArgumentException.class, () -> city.turnOnDistrict("Atlantida"));
    }

    @Test
    void statusSummarisesCity() {
        city.nightMode();

        String status = city.getStatus();

        assertTrue(status.contains("Tungi"));
        assertTrue(status.contains("8/8 yoqiq"));
        assertTrue(status.contains("1.01 kWh/soat"));
    }
}
