package app.tikkamasalla.stremio;

import android.content.Context;
import android.util.Log;

/**
 * Adds a native Compose "Mod settings" section at the top of Stremio phone's Settings screen.
 * The six private static stubs and the Click/Content/Item Kotlin Function interfaces are wired
 * at patch time by ModSettingsPatch.hookPhoneSettingsScreen so this class needs no reflection
 * on obfuscated Compose types.
 */
public final class ModSettingsPhoneEntry {

    private static final String TAG = "ModSettings";
    private static final int ITEM_KEY = 1297040385;
    private static final int CONTENT_KEY = 1297040386;
    private static final int SECTION_CHANGED = 3072;
    private static final int BUTTON_CHANGED = 25008;
    private static final int BUTTON_DEFAULT = 201;

    private static final Item ITEM = new Item();
    private static final Content CONTENT = new Content();
    private static final Click CLICK = new Click();

    private ModSettingsPhoneEntry() {
    }

    public static void addItem(Object lazyListScope) {
        if (lazyListScope == null) return;
        try {
            Object lambda = makeComposableLambda(ITEM_KEY, ITEM, true);
            if (lambda != null) {
                invokeItem(lazyListScope, lambda);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Fail add Compose settings item", t);
        }
    }

    static Object renderItem(Object composer) {
        try {
            Object content = makeComposableLambda(CONTENT_KEY, CONTENT, true);
            if (content != null) {
                callSection("Mod settings", resolveIcon(), true, content, composer, SECTION_CHANGED, 0);
            }
        } catch (Throwable t) {
            Log.w(TAG, "Fail render Mod settings section", t);
        }
        return unit();
    }

    static Object renderContent(Object composer) {
        try {
            callButtonRow("Mod settings", "Open", CLICK, composer, BUTTON_CHANGED, BUTTON_DEFAULT);
        } catch (Throwable t) {
            Log.w(TAG, "Fail render Mod settings row", t);
        }
        return unit();
    }

    static Object onOpenClick() {
        ModSettingsActivity.openFromCompose();
        return unit();
    }

    private static int resolveIcon() {
        Context ctx = ModSettingsActivity.hostContext();
        if (ctx != null) {
            try {
                String pkg = ctx.getPackageName();
                int id = ctx.getResources().getIdentifier("settings_outline", "drawable", pkg);
                if (id != 0) return id;
                id = ctx.getResources().getIdentifier("settings", "drawable", pkg);
                if (id != 0) return id;
            } catch (Throwable ignored) {
            }
        }
        return fallbackIcon();
    }

    // Replaced at patch time by ModSettingsPatch.hookPhoneSettingsScreen.
    private static int fallbackIcon() {
        return 0;
    }

    private static Object unit() {
        return null;
    }

    private static Object makeComposableLambda(int key, Object block, boolean tracked) {
        return null;
    }

    private static void invokeItem(Object lazyListScope, Object lambda) {
    }

    private static void callSection(String title, int icon, boolean divider, Object content,
                                    Object composer, int changed, int def) {
    }

    private static void callButtonRow(String label, String buttonText, Object onClick,
                                      Object composer, int changed, int def) {
    }

    public static final class Click {
        public Object invoke() {
            return ModSettingsPhoneEntry.onOpenClick();
        }
    }

    public static final class Content {
        public Object invoke(Object composer, Object changed) {
            return ModSettingsPhoneEntry.renderContent(composer);
        }
    }

    public static final class Item {
        public Object invoke(Object scope, Object composer, Object changed) {
            return ModSettingsPhoneEntry.renderItem(composer);
        }
    }
}
