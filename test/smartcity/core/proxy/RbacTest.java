package smartcity.core.proxy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import smartcity.core.CityController;
import smartcity.core.CityMode;
import smartcity.core.CityOperations;
import smartcity.core.auth.Permission;
import smartcity.core.auth.Role;
import smartcity.core.auth.User;
import smartcity.core.singleton.EventLog;
import smartcity.modules.transport.TrafficMode;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RbacTest {
    private CityController controller;

    @BeforeEach
    void setUp() {
        controller = CityController.getInstance();
        controller.reset();
        EventLog.getInstance().clear();
    }

    private CityOperations as(Role role) {
        return new CityAccessProxy(controller, new User(role.name().toLowerCase(), "", role));
    }

    @Test
    void guestCanOnlyView() {
        CityOperations guest = as(Role.GUEST);

        assertDoesNotThrow(guest::getStatus);
        assertDoesNotThrow(guest::getEnergyReport);
        assertThrows(AccessDeniedException.class, guest::nightMode);
        assertThrows(AccessDeniedException.class, () -> guest.turnOnDistrict("Chilonzor"));
        assertThrows(AccessDeniedException.class, guest::getSecurityReport);
    }

    @Test
    void deniedCallDoesNotReachController() {
        assertThrows(AccessDeniedException.class, as(Role.GUEST)::nightMode);

        assertEquals(CityMode.DAY, controller.getMode());
    }

    @Test
    void operatorControlsDailyOperations() {
        CityOperations operator = as(Role.OPERATOR);

        operator.nightMode();
        operator.setTrafficMode(TrafficMode.NORMAL);
        operator.setBrightness(70);

        assertEquals(CityMode.NIGHT, controller.getMode());
    }

    @Test
    void operatorCannotUseEmergencyOrSecurity() {
        CityOperations operator = as(Role.OPERATOR);

        AccessDeniedException e = assertThrows(AccessDeniedException.class, operator::emergencyMode);
        assertEquals(Permission.EMERGENCY, e.getPermission());
        assertThrows(AccessDeniedException.class, operator::deactivateCameras);
        assertThrows(AccessDeniedException.class, operator::getEventLog);
        assertEquals(CityMode.DAY, controller.getMode());
    }

    @Test
    void adminCanDoEverything() {
        CityOperations admin = as(Role.ADMIN);

        admin.emergencyMode();
        admin.deactivateCameras();
        admin.clearAlarm();

        assertEquals(CityMode.EMERGENCY, controller.getMode());
        assertDoesNotThrow(admin::getEventLog);
        assertDoesNotThrow(admin::getSecurityReport);
    }

    @Test
    void allowedAndDeniedActionsAreLogged() {
        as(Role.OPERATOR).nightMode();
        assertThrows(AccessDeniedException.class, as(Role.GUEST)::ecoMode);

        List<String> log = EventLog.getInstance().getEntries();

        assertEquals(2, log.size());
        assertTrue(log.get(0).contains("operator") && log.get(0).contains("NIGHT_MODE") && log.get(0).contains("✅"));
        assertTrue(log.get(1).contains("guest") && log.get(1).contains("ECO_MODE") && log.get(1).contains("rad etildi"));
    }

    @Test
    void proxyAndControllerShareTheSameInterface() {
        assertInstanceOf(CityOperations.class, controller);
        assertInstanceOf(CityOperations.class, as(Role.ADMIN));
    }
}
