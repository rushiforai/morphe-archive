package app.template.extension.hevalcontrols;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Test code: Patch settings with lists that can be saved, which only this package may start. Call {@link #reset()} afterwards. */
public final class TestSettings {
    /** What happens when a hook saves something. */
    public interface OnSave {
        /** Runs before the save counts; false refuses it. */
        boolean save();
    }

    private TestSettings() { }

    /** Starts the engine with exactly these switches (all on) and these empty lists. */
    public static void start(String[] switches, String[] lists, final OnSave onSave) {
        StringBuilder registry = new StringBuilder(RegistryCodec.HEADER_PREFIX + "1\n");
        for (String id : switches) registry.append(id).append("\tTitle\t\tA\t1\t0\t0\t\n");
        for (String id : lists) registry.append(id).append("\tTitle\t\tA\t0\t0\t0\t\tlist\n");
        HevalSettings.resetForTests();
        Registry.install(registry.toString());
        final Map<String, Object> saved = new HashMap<>();
        HevalSettings.initForTests(new Store() {
            @Override
            public Map<String, ?> readAll() {
                return new HashMap<>(saved);
            }

            @Override
            public boolean commit(Map<String, Object> puts, Collection<String> removes) {
                if (!onSave.save()) return false;
                if (removes != null) for (String key : removes) saved.remove(key);
                if (puts != null) saved.putAll(puts);
                return true;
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
