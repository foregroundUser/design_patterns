package smartcity.core.proxy;

import smartcity.core.auth.Permission;
import smartcity.core.auth.User;

public class AccessDeniedException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    private final Permission permission;

    public AccessDeniedException(User user, Permission permission) {
        super("Ruxsat yo'q: " + user + " uchun " + permission + " ruxsati berilmagan");
        this.permission = permission;
    }

    public Permission getPermission() {
        return permission;
    }
}
