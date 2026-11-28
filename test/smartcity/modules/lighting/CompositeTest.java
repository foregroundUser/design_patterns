package smartcity.modules.lighting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CompositeTest {
    private District district;
    private Street first;
    private Street second;

    @BeforeEach
    void setUp() {
        first = new Street("Bunyodkor");
        first.add(new Lamp("L-1", "Bunyodkor"));
        first.add(new Lamp("L-2", "Bunyodkor"));
        second = new Street("Qatortol");
        second.add(new Lamp("L-3", "Qatortol"));
        second.add(new Lamp("L-4", "Qatortol"));
        district = new District("Chilonzor");
        district.add(first);
        district.add(second);
    }

    @Test
    void districtCollectsLampsFromWholeTree() {
        assertEquals(4, district.getLamps().size());
    }

    @Test
    void turningOnDistrictTurnsOnEveryNestedLamp() {
        district.turnOn();

        assertTrue(district.getLamps().stream().allMatch(Lamp::isOn));
    }

    @Test
    void turningOffOneStreetKeepsOtherStreetOn() {
        district.turnOn();

        first.turnOff();

        assertTrue(first.getLamps().stream().noneMatch(Lamp::isOn));
        assertTrue(second.getLamps().stream().allMatch(Lamp::isOn));
    }

    @Test
    void brightnessReachesNestedLamps() {
        district.setBrightness(40);

        assertTrue(district.getLamps().stream().allMatch(lamp -> lamp.getBrightness() == 40));
    }

    @Test
    void leafAndCompositeAreUsedThroughSameInterface() {
        LightingComponent single = new Lamp("L-9", "Test");
        LightingComponent group = district;

        single.turnOn();
        group.turnOn();

        assertEquals(1, single.getLamps().size());
        assertEquals(4, group.getLamps().size());
    }

    @Test
    void removedStreetIsNoLongerControlled() {
        district.remove(second);

        district.turnOn();

        assertEquals(2, district.getLamps().size());
        assertTrue(second.getLamps().stream().noneMatch(Lamp::isOn));
    }

    @Test
    void lampPowerDependsOnStateAndBrightness() {
        Lamp lamp = new Lamp("L-1", "Test");
        assertEquals(0, lamp.getPowerWatts());

        lamp.turnOn();
        lamp.setBrightness(50);

        assertEquals(50, lamp.getPowerWatts());
    }

    @Test
    void invalidBrightnessIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> district.setBrightness(150));
        assertThrows(IllegalArgumentException.class, () -> new Lamp("L-1", "Test").setBrightness(-1));
    }

    @Test
    void renderShowsNestedStructure() {
        StringBuilder out = new StringBuilder();
        district.turnOn();

        district.render(out, "");

        String text = out.toString();
        assertTrue(text.contains("Tuman: Chilonzor"));
        assertTrue(text.contains("    + Ko'cha: Bunyodkor"));
        assertTrue(text.contains("        - L-1 [ON, 100%]"));
    }
}
