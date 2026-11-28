package smartcity.core.factories;

import org.junit.jupiter.api.Test;
import smartcity.modules.device.Device;
import smartcity.modules.lighting.Lamp;
import smartcity.modules.security.Camera;

import static org.junit.jupiter.api.Assertions.*;

class FactoryMethodTest {

    @Test
    void lampCreatorCreatesLamp() {
        Lamp lamp = new LampCreator().create("Bunyodkor");

        assertEquals("L-1", lamp.getId());
        assertEquals("Bunyodkor", lamp.getLocation());
    }

    @Test
    void cameraCreatorCreatesCamera() {
        Camera camera = new CameraCreator().create("Chilonzor metro");

        assertEquals("C-1", camera.getId());
        assertEquals("Chilonzor metro", camera.getLocation());
    }

    @Test
    void concreteCreatorDecidesProductThroughBaseType() {
        DeviceCreator<? extends Device> lamps = new LampCreator();
        DeviceCreator<? extends Device> cameras = new CameraCreator();

        assertInstanceOf(Lamp.class, lamps.create("A"));
        assertInstanceOf(Camera.class, cameras.create("B"));
    }

    @Test
    void creatorGivesSequentialIds() {
        LampCreator creator = new LampCreator();

        creator.create("A");
        creator.create("B");
        Lamp third = creator.create("C");

        assertEquals("L-3", third.getId());
        assertEquals(3, creator.getCreatedCount());
    }

    @Test
    void blankLocationIsRejected() {
        LampCreator creator = new LampCreator();

        assertThrows(IllegalArgumentException.class, () -> creator.create(" "));
        assertThrows(IllegalArgumentException.class, () -> creator.create(null));
        assertEquals(0, creator.getCreatedCount());
    }
}
