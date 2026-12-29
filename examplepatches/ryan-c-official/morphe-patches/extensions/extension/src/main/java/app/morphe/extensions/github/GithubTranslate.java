package app.morphe.extensions.github;

import android.content.Context;
import android.content.SharedPreferences;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

/**
 * Native side of the GitHub "Translate READMEs" patch.
 *
 * <p>The GitHub app keeps its Settings switches in the {@code settings_preferences} shared
 * preferences file; the patched Settings screen adds a "Translate READMEs" switch under
 * {@link #PREF_KEY}. This class is registered as the {@code ghTranslate} JavaScript interface
 * on the markdown WebView so the translator script can read that switch and write it back
 * when the in-page panel is used. Both sides therefore stay in sync.
 */
public final class GithubTranslate {
    /** Shared preferences file the GitHub Settings screen persists to. */
    private static final String PREFS_NAME = "settings_preferences";
    /** Key of the "Translate READMEs" switch added to the GitHub Settings screen. */
    public static final String PREF_KEY = "gh_translate_readmes";
    /** Name of the JavaScript interface the page talks to. */
    private static final String INTERFACE_NAME = "ghTranslate";

    private final Context context;

    private GithubTranslate(Context context) {
        this.context = context;
    }

    /**
     * Registers the {@code ghTranslate} interface on a markdown WebView. Called from the
     * patched WebView constructor, right after the app registers its own {@code native}.
     */
    public static void attach(WebView view) {
        try {
            view.addJavascriptInterface(new GithubTranslate(view.getContext()), INTERFACE_NAME);
        } catch (Throwable ignored) {
            // Never break the markdown WebView because of the translator bridge.
        }
    }

    private SharedPreferences prefs() {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /** Whether pages are translated automatically. On unless the user switched it off. */
    @JavascriptInterface
    public boolean isEnabled() {
        try {
            return prefs().getBoolean(PREF_KEY, true);
        } catch (Throwable error) {
            return true;
        }
    }

    /** Saves the in-page panel switch so the Settings screen stays in sync. */
    @JavascriptInterface
    public void setEnabled(boolean enabled) {
        try {
            prefs().edit().putBoolean(PREF_KEY, enabled).apply();
        } catch (Throwable ignored) {
        }
    }
}
