package dev.jason.gboardpatches.extension.vietnamesetone;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputConnectionWrapper;
import android.view.inputmethod.TextAttribute;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/**
 * Wraps the editor connection Gboard writes through, so committed and composing text uses the
 * chosen tone style. With the style off, Gboard gets its own connection back untouched.
 */
public final class GboardVietnameseToneRuntime {
    private static final String TAG = "GboardPatches";
    public static final String PREF_STYLE = "pref_vietnamese_tone_style";
    private static volatile String style;
    private static volatile ToneConnection last;
    // Held strongly: SharedPreferences keeps listeners only weakly.
    private static SharedPreferences.OnSharedPreferenceChangeListener listener;

    private GboardVietnameseToneRuntime() { }

    public static String read(SharedPreferences preferences) {
        String value = preferences == null ? null
                : preferences.getString(PREF_STYLE, GboardVietnameseToneStyle.OFF);
        return GboardVietnameseToneStyle.OLD.equals(value)
                || GboardVietnameseToneStyle.NEW.equals(value)
                ? value : GboardVietnameseToneStyle.OFF;
    }

    /** Called with every connection Gboard fetches; must never throw. */
    public static InputConnection wrap(InputConnection base) {
        try {
            if (base == null || base instanceof ToneConnection) return base;
            if (GboardVietnameseToneStyle.OFF.equals(style())) return base;
            ToneConnection cached = last;
            if (cached != null && cached.base == base) return cached;
            ToneConnection wrapper = new ToneConnection(base);
            last = wrapper;
            return wrapper;
        } catch (Throwable failure) {
            Log.w(TAG, "Vietnamese tone style failed", failure);
            return base;
        }
    }

    private static String style() {
        String current = style;
        if (current != null) return current;
        synchronized (GboardVietnameseToneRuntime.class) {
            if (style != null) return style;
            Context context = applicationContext();
            SharedPreferences preferences = GboardPatchesSettings.preferencesOrNull(context);
            // Locked storage: stay off now and look again on the next connection.
            if (preferences == null) return GboardVietnameseToneStyle.OFF;
            listener = (changed, key) -> {
                if (key == null || PREF_STYLE.equals(key)) style = read(changed);
            };
            preferences.registerOnSharedPreferenceChangeListener(listener);
            style = read(preferences);
            return style;
        }
    }

    private static Context applicationContext() {
        try {
            Object application = Class.forName("android.app.ActivityThread")
                    .getDeclaredMethod("currentApplication").invoke(null);
            return application instanceof Context context ? context : null;
        } catch (Throwable unavailable) {
            return null;
        }
    }

    private static CharSequence styled(CharSequence text) {
        try {
            return GboardVietnameseToneStyle.apply(text, style());
        } catch (Throwable failure) {
            Log.w(TAG, "Vietnamese tone style failed", failure);
            return text;
        }
    }

    private static final class ToneConnection extends InputConnectionWrapper {
        final InputConnection base;

        ToneConnection(InputConnection base) {
            super(base, false);
            this.base = base;
        }

        @Override public boolean setComposingText(CharSequence text, int newCursorPosition) {
            return super.setComposingText(styled(text), newCursorPosition);
        }

        @Override public boolean commitText(CharSequence text, int newCursorPosition) {
            return super.commitText(styled(text), newCursorPosition);
        }

        @Override public boolean setComposingText(CharSequence text, int newCursorPosition,
                TextAttribute textAttribute) {
            return super.setComposingText(styled(text), newCursorPosition, textAttribute);
        }

        @Override public boolean commitText(CharSequence text, int newCursorPosition,
                TextAttribute textAttribute) {
            return super.commitText(styled(text), newCursorPosition, textAttribute);
        }
    }
}
