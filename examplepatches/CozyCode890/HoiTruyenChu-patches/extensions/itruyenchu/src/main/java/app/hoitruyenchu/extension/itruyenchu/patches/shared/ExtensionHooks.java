package app.hoitruyenchu.extension.itruyenchu.patches.shared;

import android.app.Activity;
import android.content.Intent;
import android.util.Log;

import org.json.JSONObject;

import java.util.Map;

/**
 * Optional extension hook point loaded via reflection ({@code ExtraPatches}) when present in the
 * build. Lets downstream builds add settings, commands, and UI sections in separate files without
 * modifying shared classes.
 */
public final class ExtensionHooks {
    private static final String TAG = "HTC-Hooks";
    private static final String PROVIDER_CLASS =
            "app.hoitruyenchu.extension.itruyenchu.patches.shared.ExtraPatches";

    public interface SettingsHost {
        Activity activity();
        void header(String title);
        void toggle(String key, String title, String summary, boolean enabled);
        void choice(String key, String title, boolean enabled, Object[] values, String[] labels);
        void action(String title, String summary, boolean enabled, Runnable onClick);
        void reset(String prefix, String name);
        void confirm(String title, String message, Runnable onYes);
        void toast(String text);
        String formatSize(long bytes);
        int dp(int value);
        void render();
        void startForResult(Intent intent, int requestCode);
    }

    public interface Provider {
        void registerSettings(Map<String, Object> defaults);
        void appendSettingsJson(JSONObject json);
        boolean handleCommand(String cmd, JSONObject data);
        void renderSettings(SettingsHost host);
        boolean onSettingsActivityResult(Activity activity, int requestCode, int resultCode,
                                         Intent data, Runnable refresh);
    }

    private static volatile boolean loaded;
    private static volatile Provider cached;

    private ExtensionHooks() {
    }

    private static Provider provider() {
        if (loaded) return cached;
        synchronized (ExtensionHooks.class) {
            if (loaded) return cached;
            try {
                Class<?> cls = Class.forName(PROVIDER_CLASS);
                Object instance = cls.getDeclaredConstructor().newInstance();
                if (instance instanceof Provider) {
                    cached = (Provider) instance;
                }
            } catch (ClassNotFoundException ignored) {
                cached = null;
            } catch (Throwable t) {
                Log.w(TAG, "failed to load optional provider", t);
                cached = null;
            }
            loaded = true;
            return cached;
        }
    }

    public static void registerSettings(Map<String, Object> defaults) {
        Provider p = provider();
        if (p != null) {
            try {
                p.registerSettings(defaults);
            } catch (Throwable t) {
                Log.w(TAG, "registerSettings failed", t);
            }
        }
    }

    public static void appendSettingsJson(JSONObject json) {
        Provider p = provider();
        if (p != null) {
            try {
                p.appendSettingsJson(json);
            } catch (Throwable t) {
                Log.w(TAG, "appendSettingsJson failed", t);
            }
        }
    }

    public static boolean handleCommand(String cmd, JSONObject data) {
        Provider p = provider();
        if (p != null) {
            try {
                return p.handleCommand(cmd, data);
            } catch (Throwable t) {
                Log.w(TAG, "handleCommand failed", t);
            }
        }
        return false;
    }

    public static void renderSettings(SettingsHost host) {
        Provider p = provider();
        if (p != null) {
            try {
                p.renderSettings(host);
            } catch (Throwable t) {
                Log.w(TAG, "renderSettings failed", t);
            }
        }
    }

    public static boolean onSettingsActivityResult(Activity activity, int requestCode, int resultCode,
                                                   Intent data, Runnable refresh) {
        Provider p = provider();
        if (p != null) {
            try {
                return p.onSettingsActivityResult(activity, requestCode, resultCode, data, refresh);
            } catch (Throwable t) {
                Log.w(TAG, "onSettingsActivityResult failed", t);
            }
        }
        return false;
    }
}
