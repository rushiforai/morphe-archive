package app.tweakbox.extension.reddit;

import android.content.Context;
import android.util.Log;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Hooks of the navigation bar patch: lays out the tab list Reddit built as the viewer saved it. */
@SuppressWarnings("unused")
public final class Dock {
    private static final String TAG = "Tweakbox";
    private static volatile WeakReference<Object> builder = new WeakReference<>(null);

    private Dock() {}

    /** Reddit starts building the list. Its builder holds a model for every tab it may show. */
    public static void begin(Object owner) {
        builder = new WeakReference<>(owner);
    }

    /** Reddit's list, just before Reddit freezes it. */
    public static void arrange(List<Object> tabs) {
        try {
            if (tabs.isEmpty()) return;
            List<String> reddit = new ArrayList<>();
            for (Object model : tabs) reddit.add(DockTabs.tab(model).name());
            DockSettings.reddit = reddit;
            Context context = AppContext.get();
            if (context == null || !ExtraFeatures.enabled(context, ExtraFeatures.DOCK)
                    || !DockSettings.customized(context)) return;
            Map<String, Object> models = models(tabs, context);
            List<Object> arranged = new ArrayList<>();
            for (String name : DockSettings.shown(context)) {
                Object model = models.get(name);
                if (model != null && arranged.size() < DockSettings.MAX_SHOWN) arranged.add(model);
            }
            if (arranged.isEmpty()) return;
            tabs.clear();
            tabs.addAll(arranged);
            if (Diagnostics.RECORDING) Diagnostics.event("navigation delegated tabs=" + arranged.size());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError failure) {
            Log.w(TAG, "Could not arrange the navigation bar", failure);
        }
    }

    /** Reddit's chosen models first, then the builder's other models, then Chat. */
    private static Map<String, Object> models(List<Object> tabs, Context context) throws ReflectiveOperationException {
        Map<String, Object> models = new LinkedHashMap<>();
        Class<?> type = tabs.get(0).getClass();
        for (Object model : tabs) models.put(DockTabs.tab(model).name(), model);
        Object owner = builder.get();
        if (owner != null) {
            for (Field field : owner.getClass().getDeclaredFields()) {
                if (field.getType() != type) continue;
                field.setAccessible(true);
                Object model = field.get(owner);
                if (model == null) continue;
                String name = DockTabs.tab(model).name();
                if (!models.containsKey(name)) models.put(name, model);
            }
        }
        if (!models.containsKey("Chat")) models.put("Chat", DockTabs.chat(context, tabs.get(0)));
        return models;
    }
}
