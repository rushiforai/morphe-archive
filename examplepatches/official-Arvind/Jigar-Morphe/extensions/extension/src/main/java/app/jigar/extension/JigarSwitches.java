/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to
 * this code.
 */

package app.jigar.extension;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;

/**
 * The switches for behaviour a patch built in but the user may turn off: Splitwise's AMOLED black and
 * Truecaller's after-call screen. Both default to on, so an install behaves as before until the user flips one.
 * Stored in Jigar's own preferences, so Backup &amp; restore and Reset cover them.
 */
public final class JigarSwitches {
    static final String AMOLED = "amoled_black";
    static final String MATERIAL_YOU = "material_you";
    static final String HIDE_AFTER_CALL = "hide_after_call";
    static final String ANONYMOUS_VIEW = "anonymous_profile_view";
    static final String ANONYMOUS_SEARCH = "anonymous_search";

    /** Name of the night theme overlay the AMOLED patch adds (values: empty, values-night: the black items). */
    private static final String AMOLED_STYLE = "JigarAmoledBlack";

    /** Name of the night overlay the Material You patch adds: the same attributes, filled with the system tones. */
    private static final String MATERIAL_YOU_STYLE = "JigarMaterialYou";

    private JigarSwitches() {
    }

    // region IMO

    static final String IMO_VOICE = "imo_hide_voice";
    static final String IMO_SCREENSHOTS = "imo_screenshots";
    static final String IMO_SUGGESTIONS = "imo_hide_suggestions";
    static final String IMO_STORY_CALL = "imo_story_call";
    static final String IMO_SEND_APK = "imo_send_apk";
    static final String IMO_BURN = "imo_burn";
    static final String IMO_PREMIUM = "imo_hide_premium";

    /** A patched IMO behaviour that is on until the user turns it off. Read when the behaviour is used. */
    public static boolean imoOn(String key) {
        return imo(key, true);
    }

    /** A patched IMO behaviour that is off until the user turns it on. */
    public static boolean imoOff(String key) {
        return imo(key, false);
    }

    public static boolean imo(String key, boolean byDefault) {
        try {
            Context context = JigarLog.application();
            return context == null ? byDefault : JigarPrefs.store(context).getBoolean(key, byDefault);
        } catch (Throwable error) {
            return byDefault;
        }
    }

    // endregion

    public static boolean get(Context context, String key) {
        return context != null && JigarPrefs.store(context).getBoolean(key, true);
    }

    public static void set(Context context, String key, boolean on) {
        JigarPrefs.store(context).edit().putBoolean(key, on).apply();
    }

    // region Truecaller

    /** Called at the start of Truecaller's after-call entry (dm1.a): true = skip the screen. */
    public static boolean hideAfterCall() {
        try {
            return get(JigarLog.application(), HIDE_AFTER_CALL);
        } catch (Throwable error) {
            return true;
        }
    }

    /** Called before Truecaller reports a profile view: true = do not tell the other person. */
    public static boolean anonymousProfileView() {
        try {
            return get(JigarLog.application(), ANONYMOUS_VIEW);
        } catch (Throwable error) {
            return true;
        }
    }

    /** Called before Truecaller reports a number search: true = do not tell that person you searched for them. */
    public static boolean anonymousSearch() {
        try {
            boolean on = get(JigarLog.application(), ANONYMOUS_SEARCH);
            if (on) JigarLog.debug("search not reported (anonymous search)");
            return on;
        } catch (Throwable error) {
            return true;
        }
    }

    // endregion

    // region Splitwise AMOLED

    /**
     * Registers the hook that layers the black night overlay onto every Splitwise screen's theme before it is
     * created. Called once from MenuProvider at app start; does nothing unless the AMOLED patch is in this
     * install. The switch is read once per process, so a change needs a restart (the screen offers one).
     */
    static void installAmoled(Context context) {
        installAmoled(context, null);
    }

    /** Material You, layered under the black overlay when both are on: black backgrounds, wallpaper-toned cards. */
    static void installMaterialYou(Context context) {
        installAmoled(context, context);
    }

    private static void installAmoled(Context context, Context alsoMaterialYou) {
        if (context == null || Build.VERSION.SDK_INT < 29) return;
        boolean amoled = MenuInfo.on(context, "app.jigar.menu.amoled") && get(context, AMOLED);
        boolean materialYou = Build.VERSION.SDK_INT >= 31
                && MenuInfo.on(context, "app.jigar.menu.materialyou") && get(context, MATERIAL_YOU);
        if (!amoled && !materialYou) return;
        int overlay = 0;
        int material = 0;
        if (amoled) {
            overlay = context.getResources().getIdentifier(AMOLED_STYLE, "style", context.getPackageName());
            if (overlay == 0) {
                JigarLog.note("amoled: overlay style missing");
                amoled = false;
            }
        }
        if (materialYou) {
            material = context.getResources().getIdentifier(MATERIAL_YOU_STYLE, "style", context.getPackageName());
            if (material == 0) {
                JigarLog.note("material you: overlay style missing");
                materialYou = false;
            }
        }
        if (!amoled && !materialYou) return;
        amoledOn = amoled;
        materialYouOn = materialYou;
        final int blackOverlay = amoled ? overlay : 0;
        final int youOverlay = materialYou ? material : 0;
        Application app = (Application) context.getApplicationContext();
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPreCreated(Activity activity, Bundle state) {
                // Before onCreate, so the first frame is already black. In light mode the overlay resolves to
                // the empty values/ copy and changes nothing.
                if (activity instanceof MenuActivity) return;
                try {
                    // Material You first, AMOLED black last: with both on, the backgrounds end up black and the
                    // cards and raised surfaces keep the wallpaper's tone (the black overlay does not touch them).
                    if (youOverlay != 0) activity.getTheme().applyStyle(youOverlay, true);
                    if (blackOverlay != 0) activity.getTheme().applyStyle(blackOverlay, true);
                } catch (Throwable error) {
                    JigarLog.note("theme overlay: " + error);
                }
            }

            @Override
            public void onActivityCreated(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle state) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static volatile boolean amoledOn;
    private static volatile boolean materialYouOn;

    /** Background of the group totals charts, which take a colour string instead of following the theme. */
    public static String chartBackground() {
        if (amoledOn) return "#000000";
        return materialYouOn ? systemBackground() : "#202224";
    }

    /** The neutral tone the wallpaper gives the background, as a hex string, for the charts drawn on a canvas. */
    private static String systemBackground() {
        try {
            Context context = JigarLog.application();
            if (context != null && Build.VERSION.SDK_INT >= 31) {
                int colour = context.getColor(android.R.color.system_neutral1_900);
                return String.format("#%06X", colour & 0xFFFFFF);
            }
        } catch (Throwable ignored) {
            // Falls back to the app's own grey.
        }
        return "#202224";
    }

    // endregion
}
