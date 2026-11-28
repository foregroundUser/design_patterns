package smartcity.core.singleton;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Pattern: Singleton (eager initialization)
 * Purpose: One shared audit journal for the whole application,
 * so every allowed or denied action ends up in the same place.
 */
public final class EventLog {
    private static final EventLog INSTANCE = new EventLog();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final List<String> entries = new ArrayList<>();

    private EventLog() {
    }

    public static EventLog getInstance() {
        return INSTANCE;
    }

    public synchronized void record(String username, String action, boolean allowed) {
        entries.add(String.format("[%s] %-9s %-24s %s",
                LocalTime.now().format(TIME), username, action, allowed ? "✅" : "❌ rad etildi"));
    }

    public synchronized List<String> getEntries() {
        return List.copyOf(entries);
    }

    public synchronized void clear() {
        entries.clear();
    }
}
