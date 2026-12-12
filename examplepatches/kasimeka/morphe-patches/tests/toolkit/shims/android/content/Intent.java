package android.content;

import java.util.HashMap;
import java.util.Map;

public class Intent {
    public static final String ACTION_BATTERY_CHANGED = "android.intent.action.BATTERY_CHANGED";

    private final Map<String, Integer> intExtras = new HashMap<>();

    public Intent putExtra(String name, int value) {
        intExtras.put(name, value);
        return this;
    }

    public int getIntExtra(String name, int defaultValue) {
        Integer v = intExtras.get(name);
        return v != null ? v : defaultValue;
    }
}
