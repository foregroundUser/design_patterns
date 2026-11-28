package smartcity.core.auth;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {
    private final AuthService auth = new AuthService();

    @Test
    void validCredentialsReturnUserWithRole() {
        assertEquals(Role.ADMIN, auth.login("admin", "admin123").orElseThrow().getRole());
        assertEquals(Role.OPERATOR, auth.login("operator", "op123").orElseThrow().getRole());
    }

    @Test
    void wrongPasswordOrUnknownUserIsRejected() {
        assertTrue(auth.login("admin", "wrong").isEmpty());
        assertTrue(auth.login("hacker", "admin123").isEmpty());
    }

    @Test
    void guestHasOnlyViewPermissions() {
        assertEquals(EnumSet.of(Permission.VIEW_STATUS, Permission.VIEW_ENERGY),
                auth.guest().getRole().getPermissions());
    }

    @Test
    void adminHasEveryPermission() {
        for (Permission permission : Permission.values()) {
            assertTrue(Role.ADMIN.has(permission), permission.name());
        }
    }

    @Test
    void operatorHasNoSecurityOrEmergencyAccess() {
        assertFalse(Role.OPERATOR.has(Permission.CONTROL_SECURITY));
        assertFalse(Role.OPERATOR.has(Permission.EMERGENCY));
        assertFalse(Role.OPERATOR.has(Permission.VIEW_LOGS));
        assertTrue(Role.OPERATOR.has(Permission.CHANGE_MODE));
    }
}
