package smartcity.core.builders;

import org.junit.jupiter.api.Test;
import smartcity.modules.transport.TrafficLight;
import smartcity.modules.transport.TrafficMode;

import static org.junit.jupiter.api.Assertions.*;

class BuilderTest {

    @Test
    void buildsTrafficLightWithGivenValues() {
        TrafficLight light = new TrafficLightBuilder("T-1")
                .location("Amir Temur")
                .redDuration(40)
                .greenDuration(35)
                .yellowDuration(4)
                .withPedestrianButton()
                .build();

        assertEquals("T-1", light.getId());
        assertEquals("Amir Temur", light.getLocation());
        assertEquals(40, light.getRedSeconds());
        assertEquals(35, light.getGreenSeconds());
        assertEquals(4, light.getYellowSeconds());
        assertTrue(light.hasPedestrianButton());
    }

    @Test
    void appliesDefaultsForSkippedSteps() {
        TrafficLight light = new TrafficLightBuilder("T-2").location("Bodomzor").build();

        assertEquals(30, light.getRedSeconds());
        assertEquals(25, light.getGreenSeconds());
        assertEquals(5, light.getYellowSeconds());
        assertFalse(light.hasPedestrianButton());
        assertEquals(TrafficMode.NORMAL, light.getMode());
    }

    @Test
    void missingLocationFailsOnBuild() {
        TrafficLightBuilder builder = new TrafficLightBuilder("T-3").redDuration(20);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    void nonPositiveDurationIsRejected() {
        TrafficLightBuilder builder = new TrafficLightBuilder("T-4");

        assertThrows(IllegalArgumentException.class, () -> builder.redDuration(0));
        assertThrows(IllegalArgumentException.class, () -> builder.greenDuration(-5));
    }
}
