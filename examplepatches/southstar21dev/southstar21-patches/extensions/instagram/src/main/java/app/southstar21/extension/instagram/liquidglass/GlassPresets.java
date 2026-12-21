package app.southstar21.extension.instagram.liquidglass;

import android.app.Activity;
import android.content.SharedPreferences;
import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.Settings;
import app.southstar21.extension.instagram.settings.StringSetting;

/**
 * What the Look studio does with Liquid Glass: set it on or off as part of a whole look, say what
 * is on, and open the Glass studio. The settings stay package-private; this is the way in.
 * "On" is the light glass: the floating bar, the header, the share menu, comments and chats. A
 * look never touches the chat blur or the frosted screen edges, and never turns glass off that it
 * didn't turn on itself: {@link #release} only undoes what {@link #apply} switched on.
 */
public final class GlassPresets {
    private GlassPresets() {
    }

    public static final int OFF = 0, ON = 1, CUSTOM = 2;

    /** The keys of the switches a look turned on, comma separated; not shown in any menu. */
    private static final StringSetting OWNED = new StringSetting("look_glass_owned", "Glass a look turned on",
            null, "", 1000);

    /** What apply() and release() set each switch to, so the listener tells their changes from yours. */
    private static final Map<String, Boolean> EXPECTED = new HashMap<>();

    /** Held here: the preferences only keep a weak reference to their listeners. */
    private static SharedPreferences.OnSharedPreferenceChangeListener ownedListener;

    /**
     * Forgets a switch a look turned on as soon as it changes some other way: by hand in the
     * menu or the Glass studio, or by a reset. Called once as Instagram starts and on apply.
     */
    static synchronized void watchOwned() {
        if (ownedListener != null) return;
        try {
            if (!available()) return;
            SharedPreferences prefs = Settings.preferencesOrNull();
            if (prefs == null) return;
            ownedListener = (shared, key) -> {
                try {
                    onChanged(key);
                } catch (Throwable t) {
                    Log.w(LiquidGlassNavBarPatch.TAG, "Glass ownership check failed: " + t);
                }
            };
            prefs.registerOnSharedPreferenceChangeListener(ownedListener);
        } catch (Throwable t) {
            Log.w(LiquidGlassNavBarPatch.TAG, "Glass ownership watch failed: " + t);
        }
    }

    private static void onChanged(String key) {
        if (key == null || key.equals(OWNED.key)) return;
        Set<String> owned = owned();
        if (!owned.contains(key)) return;
        Boolean expected;
        synchronized (EXPECTED) {
            expected = EXPECTED.remove(key);
        }
        for (BooleanSetting s : switches()) {
            if (!s.key.equals(key)) continue;
            // Our own change: still the look's.
            if (expected != null && expected == s.get()) return;
            owned.remove(key);
            OWNED.set(String.join(",", owned));
            return;
        }
    }

    /** Forgets every switch looks turned on, for "Reset all settings". */
    public static void forget() {
        try {
            OWNED.reset();
            synchronized (EXPECTED) {
                EXPECTED.clear();
            }
        } catch (Throwable t) {
            Log.w(LiquidGlassNavBarPatch.TAG, "Glass ownership reset failed: " + t);
        }
    }

    /** Sets {@code s} to {@code on}, noting it as a look's change, not yours. */
    private static void setOwn(BooleanSetting s, boolean on) {
        synchronized (EXPECTED) {
            EXPECTED.put(s.key, on);
        }
        s.set(on);
    }

    /** Every switch a look turns on: the two patch switches, then the parts. */
    private static List<BooleanSetting> switches() {
        List<BooleanSetting> all = new ArrayList<>();
        all.add(LiquidGlassNavBarPatch.SETTINGS.enabled);
        all.add(LiquidGlassNavBarPatch.EFFECTS.enabled);
        all.addAll(Arrays.asList(parts()));
        return all;
    }

    /** The parts a look switches together, besides the two patch switches. */
    private static BooleanSetting[] parts() {
        return new BooleanSetting[]{LiquidGlassNavBarPatch.HEADER_BLUR, LiquidGlassNavBarPatch.GLASS_HEADER_BUTTONS,
                LiquidGlassNavBarPatch.GLASS_SHARE_MENU, LiquidGlassNavBarPatch.GLASS_COMMENTS,
                LiquidGlassNavBarPatch.GLASS_CHATS};
    }

    /** Whether Liquid Glass is part of the patched app, so a look can reach it. */
    public static boolean available() {
        return LiquidGlassNavBarPatch.isIncluded();
    }

    /** OFF when the bar and the other glass are both off, ON when a look's glass is all on, else CUSTOM. */
    public static int state() {
        boolean bar = LiquidGlassNavBarPatch.SETTINGS.enabled.get();
        boolean effects = LiquidGlassNavBarPatch.EFFECTS.enabled.get();
        if (!bar && !effects) return OFF;
        if (!bar || !effects) return CUSTOM;
        for (BooleanSetting s : parts()) if (!s.get()) return CUSTOM;
        return ON;
    }

    /**
     * Switches the glass of a look on ({@code true}), noting each switch it turned on, or gives
     * back what looks turned on ({@code false}, see {@link #release}). The bar's style, the chat
     * blur and the glass studio's values stay yours.
     */
    public static void apply(boolean on) {
        if (!available()) return;
        if (!on) {
            release();
            return;
        }
        watchOwned();
        Set<String> owned = owned();
        List<BooleanSetting> turnOn = new ArrayList<>();
        for (BooleanSetting s : switches()) {
            if (s.get()) continue;
            turnOn.add(s);
            owned.add(s.key);
        }
        // Noted first, so the listener sees them as the look's when they change.
        OWNED.set(String.join(",", owned));
        for (BooleanSetting s : turnOn) setOwn(s, true);
    }

    /**
     * Turns off what a look turned on and is still on, then forgets it. What you switched on
     * yourself, or changed by hand since (see {@link #watchOwned}), stays as it is.
     */
    public static void release() {
        if (!available()) return;
        Set<String> owned = owned();
        if (owned.isEmpty()) return;
        // Forgotten first, so the listener has nothing to drop.
        OWNED.set("");
        for (BooleanSetting s : switches()) {
            if (owned.contains(s.key) && s.get()) s.set(false);
        }
    }

    private static Set<String> owned() {
        Set<String> keys = new LinkedHashSet<>();
        for (String key : OWNED.get().split(",")) if (!key.isEmpty()) keys.add(key);
        return keys;
    }

    /** What is on, in a few words, for the studio's Glass row. */
    public static String summary() {
        List<String> on = new ArrayList<>();
        if (LiquidGlassNavBarPatch.SETTINGS.isActive() && !LiquidGlassNavBarPatch.solidNow()) on.add("tab bar");
        if (LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.HEADER_BLUR)) on.add("header");
        if (LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_SHARE_MENU)
                || LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_COMMENTS)) on.add("sheets");
        if (LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.GLASS_CHATS)) on.add("chats");
        if (LiquidGlassNavBarPatch.effect(LiquidGlassNavBarPatch.REELS_BLUR)) on.add("Reels");
        if (on.isEmpty()) return "Off";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < on.size(); i++) {
            String name = on.get(i);
            if (i == 0) name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
            out.append(i == 0 ? "" : ", ").append(name);
        }
        return out.toString();
    }

    /** Opens the Glass studio over the caller; [onClose] runs once it is closed. */
    public static void open(Activity activity, Runnable onClose) {
        GlassStudio.open(activity, null, onClose, null);
    }
}
