package smartcity.core.auth;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class AuthService {
    private final Map<String, User> users = new LinkedHashMap<>();

    public AuthService() {
        users.put("admin", new User("admin", "admin123", Role.ADMIN));
        users.put("operator", new User("operator", "op123", Role.OPERATOR));
    }

    public void register(User user) {
        users.put(user.getUsername(), user);
    }

    public Optional<User> login(String username, String password) {
        return Optional.ofNullable(users.get(username))
                .filter(user -> user.checkPassword(password));
    }

    public User guest() {
        return new User("guest", "", Role.GUEST);
    }
}
