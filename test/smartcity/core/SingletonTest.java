package smartcity.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartcity.core.singleton.EventLog;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

class SingletonTest {

    @BeforeEach
    void setUp() {
        CityController.getInstance().reset();
    }

    @Test
    void controllerHasSingleInstance() {
        assertSame(CityController.getInstance(), CityController.getInstance());
    }

    @Test
    void eventLogHasSingleInstance() {
        assertSame(EventLog.getInstance(), EventLog.getInstance());
    }

    @Test
    void stateIsSharedThroughEveryReference() {
        CityController first = CityController.getInstance();
        CityController second = CityController.getInstance();

        first.nightMode();

        assertEquals(CityMode.NIGHT, second.getMode());
    }

    @Test
    void constructorsAreNotPublic() {
        for (Class<?> type : new Class<?>[]{CityController.class, EventLog.class}) {
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                assertTrue(Modifier.isPrivate(constructor.getModifiers()), type.getSimpleName());
            }
        }
    }
}
