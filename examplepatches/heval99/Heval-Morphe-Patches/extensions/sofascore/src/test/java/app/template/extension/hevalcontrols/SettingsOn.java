package app.template.extension.hevalcontrols;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Test code: runs a hook with settings switched on, which only this package may do. Call {@link #reset()} afterwards. */
public final class SettingsOn {
    private SettingsOn() { }

    /** Starts the engine with exactly these switches in the app, all on, and the list {@code listId} (or null) with these picks. */
    public static void start(String listId, Set<String> picks, String... switches) {
        StringBuilder registry = new StringBuilder(RegistryCodec.HEADER_PREFIX + "1\n");
        for (String id : switches) registry.append(id).append("\tTitle\t\tA\t1\t0\t0\t\n");
        if (listId != null) registry.append(listId).append("\tTitle\t\tA\t0\t0\t0\t\tlist\n");
        HevalSettings.resetForTests();
        Registry.install(registry.toString());
        final Map<String, Object> saved = listId == null ? Collections.<String, Object>emptyMap()
                : new HashMap<>(Collections.<String, Object>singletonMap(HevalSettings.LIST_PREFIX + listId, picks));
        HevalSettings.initForTests(new Store() {
            @Override
            public Map<String, ?> readAll() {
                return saved;
            }

            @Override
            public boolean commit(Map<String, Object> puts, Collection<String> removes) {
                return false;
            }

            @Override
            public void setOnChange(Runnable listener) {
            }
        });
    }

    public static void reset() {
        HevalSettings.resetForTests();
        Registry.install(null);
    }
}
