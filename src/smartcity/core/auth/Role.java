package smartcity.core.auth;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

import static smartcity.core.auth.Permission.*;

public enum Role {
    ADMIN("Administrator", EnumSet.allOf(Permission.class)),
    OPERATOR("Operator", EnumSet.of(VIEW_STATUS, VIEW_ENERGY, CONTROL_LIGHTING, CONTROL_TRAFFIC, CHANGE_MODE)),
    GUEST("Mehmon", EnumSet.of(VIEW_STATUS, VIEW_ENERGY));

    private final String title;
    private final Set<Permission> permissions;

    Role(String title, Set<Permission> permissions) {
        this.title = title;
        this.permissions = Collections.unmodifiableSet(permissions);
    }

    public String getTitle() {
        return title;
    }

    public Set<Permission> getPermissions() {
        return permissions;
    }

    public boolean has(Permission permission) {
        return permissions.contains(permission);
    }
}
