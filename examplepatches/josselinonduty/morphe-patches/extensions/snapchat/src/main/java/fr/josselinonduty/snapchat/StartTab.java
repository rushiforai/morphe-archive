package fr.josselinonduty.snapchat;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public final class StartTab {
    private StartTab() {}

    static final String KEY = "start_tab";

    /** Tab bar order: Snapchat's name for the tab, its label, the switch that removes it. */
    private static final String[][] TABS = {
        {"MAP", "Map", Features.MAP_TAB},
        {"CHAT", "Chat", null},
        {"CAMERA", "Camera", null},
        {"DISCOVER", "Stories", Features.STORIES_TAB},
        {"SPOTLIGHT", "Spotlight", Features.SPOTLIGHT_TAB},
    };

    static List<String[]> available(Bundle flags) {
        List<String[]> tabs = new ArrayList<>();
        for (String[] tab : TABS) {
            // A switch left on by an earlier build removes nothing without its patch.
            if (tab[2] == null
                    || !flags.getBoolean(SettingsActivity.META_PREFIX + tab[2], false)
                    || !Features.isOn(tab[2])) {
                tabs.add(tab);
            }
        }
        return tabs;
    }

    /** The chosen tab's name, or null to leave the choice to Snapchat. */
    private static String chosen() {
        Context context = Features.app();
        if (context == null) return null;
        try {
            String name = Features.prefs(context).getString(KEY, null);
            Bundle flags = SettingsActivity.metaData(context);
            if (name == null || !flags.getBoolean(SettingsActivity.META_PREFIX + KEY, false)) {
                return null;
            }
            for (String[] tab : available(flags)) {
                if (tab[0].equals(name)) return name;
            }
        } catch (RuntimeException error) {
            Log.w("PatchSettings", "default tab unreadable", error);
        }
        return null;
    }

    // Hooks called from patched bytecode.

    /** Tells whether the last open tab must not be restored. */
    public static boolean overrides() {
        return chosen() != null;
    }

    /** Puts the chosen tab into Snapchat's launch tab result, whose field names are obfuscated. */
    public static void apply(Object result) {
        String name = chosen();
        if (name == null) return;
        try {
            for (Field field : result.getClass().getDeclaredFields()) {
                Object[] values = field.getType().getEnumConstants();
                if (values == null) continue;
                for (Object value : values) {
                    if (((Enum<?>) value).name().equals(name)) {
                        field.setAccessible(true);
                        field.set(result, value);
                        return;
                    }
                }
            }
            Log.w("PatchSettings", "no launch tab named " + name);
        } catch (ReflectiveOperationException | RuntimeException error) {
            Log.w("PatchSettings", "default tab not applied", error);
        }
    }
}
