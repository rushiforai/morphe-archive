/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.warp;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * Runtime hooks and settings entry for the 1.1.1.1 Extra screen. Every helper
 * reads its switch live from {@link WarpExtraSettings}, so changing a switch
 * takes effect without restarting the app.
 */
public final class WarpExtraRuntime {
    private static final String TAG = "WarpExtra";
    private static final String ROW_TAG = "warp_extra_row";
    private static final String ROW_TITLE = "1.1.1.1 Extra";
    private static final String ROW_VALUE = "Runtime switches";
    private static final String WARP_PACKAGE = "com.cloudflare.onedotonedotonedotone";
    private static final String WARP_PLUS_STATE = "com.cloudflare.app.data.warpapi.WarpPlusState";
    private static final String VIEW_EXTENSIONS = "com.cloudflare.app.helpers.ViewExtensionsKt";

    private WarpExtraRuntime() {}

    /** Injected into {@code App.onCreate()} to bind the preferences early. */
    public static void install(Context context) {
        WarpExtraPreferences.init(context);
    }

    // ---------------------------------------------------------------------
    // Runtime switches read by the patched hooks
    // ---------------------------------------------------------------------

    public static boolean disableUpdateNag() {
        return WarpExtraSettings.DISABLE_UPDATE_NAG.get();
    }

    public static boolean disableSslPinning() {
        return WarpExtraSettings.DISABLE_SSL_PINNING.get();
    }

    /**
     * Replaces the WARP+ account type parameter when the spoof switch is on,
     * otherwise returns the server value unchanged.
     */
    public static Object warpPlusState(Object original) {
        if (!WarpExtraSettings.SPOOF_WARP_PLUS.get()) {
            return original;
        }
        try {
            Class<?> stateClass = Reflect.loadClass(WARP_PLUS_STATE);
            return Reflect.field(stateClass, "UNLIMITED").getStatic();
        } catch (Throwable error) {
            Log.w(TAG, "Unable to resolve WarpPlusState.UNLIMITED", error);
            return original;
        }
    }

    public static Boolean unlockSwitchLocked(Boolean original) {
        return WarpExtraSettings.UNLOCK_CONNECTION_MODES.get() ? Boolean.FALSE : original;
    }

    public static Boolean unlockManagedMode(Boolean original) {
        return WarpExtraSettings.UNLOCK_CONNECTION_MODES.get() ? Boolean.FALSE : original;
    }

    public static Boolean unlockAllowModeSwitch(Boolean original) {
        return WarpExtraSettings.UNLOCK_CONNECTION_MODES.get() ? Boolean.TRUE : original;
    }

    public static Boolean unlockAllowedToLeave(Boolean original) {
        return WarpExtraSettings.UNLOCK_CONNECTION_MODES.get() ? Boolean.TRUE : original;
    }

    public static boolean manageDevicesPermission(boolean original) {
        return WarpExtraSettings.BYPASS_MANAGE_DEVICES_GATE.get() || original;
    }

    public static boolean managedDevicePostureBypass() {
        return WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.get();
    }

    public static boolean managedDeviceAlwaysOn(boolean original) {
        return WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.get() ? false : original;
    }

    public static boolean managedDeviceSwitchLocked(boolean original) {
        return WarpExtraSettings.MANAGED_DEVICE_POSTURE_BYPASS.get() ? false : original;
    }

    public static boolean hideUpsell() {
        return WarpExtraSettings.HIDE_UPSELL.get();
    }

    /** Applies the stock visibility value unless the upsell-hiding switch is on. */
    public static void applyUpsellVisibility(View view, int originalVisibility) {
        if (view == null) {
            return;
        }
        view.setVisibility(hideUpsell() ? View.GONE : originalVisibility);
    }

    /** Mirrors the app's show call (ViewExtensionsKt.f) unless upsell hiding is on. */
    public static void showUpsellView(View view) {
        if (view == null) {
            return;
        }
        if (hideUpsell()) {
            view.setVisibility(View.GONE);
            return;
        }
        try {
            Class<?> extensions = Reflect.loadClass(VIEW_EXTENSIONS);
            ReflectMethod show = Reflect.method(extensions, "f", View.class);
            show.invokeStatic(view);
        } catch (Throwable error) {
            view.setVisibility(View.VISIBLE);
        }
    }

    /** Hides the view only while the upsell-hiding switch is on. */
    public static void hideUpsellView(View view) {
        if (view != null && hideUpsell()) {
            view.setVisibility(View.GONE);
        }
    }

    // ---------------------------------------------------------------------
    // Settings screen entry
    // ---------------------------------------------------------------------

    public static void attachSettingsRow(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            WarpExtraPreferences.init(activity);
            attachSettingsRowInternal(activity);
        } catch (Throwable t) {
            Log.w(TAG, "Unable to attach Extra settings row", t);
        }
    }

    private static int id(Activity activity, String name) {
        Resources res = activity.getResources();
        int id = res.getIdentifier(name, "id", activity.getPackageName());
        if (id != 0) {
            return id;
        }
        return res.getIdentifier(name, "id", WARP_PACKAGE);
    }

    private static void attachSettingsRowInternal(Activity activity) {
        // Place the entry right below the Advanced row in the WARP Settings
        // screen opened from the drawer.
        int anchorId = id(activity, "moreSettingsBtn");
        if (anchorId == 0) {
            return;
        }
        View anchor = activity.findViewById(anchorId);
        if (anchor == null || anchor.getParent() == null) {
            return;
        }
        ViewGroup parent = (ViewGroup) anchor.getParent();
        if (parent.findViewWithTag(ROW_TAG) != null) {
            return;
        }
        int layoutId = activity.getResources().getIdentifier(
                "layout_settings_row", "layout", activity.getPackageName());
        if (layoutId == 0) {
            layoutId = activity.getResources().getIdentifier(
                    "layout_settings_row", "layout", WARP_PACKAGE);
        }
        if (layoutId == 0) {
            return;
        }
        View row = LayoutInflater.from(activity).inflate(layoutId, parent, false);
        row.setTag(ROW_TAG);
        View topSeparator = row.findViewById(id(activity, "rowTopSeparator"));
        if (topSeparator != null) {
            // The stock separator below the Advanced row already sits above us.
            topSeparator.setVisibility(View.GONE);
        }
        TextView title = row.findViewById(id(activity, "rowTitle"));
        TextView value = row.findViewById(id(activity, "rowValueLong"));
        if (title == null || value == null) {
            return;
        }
        View outerDescription = row.findViewById(id(activity, "rowOuterDescription"));
        if (outerDescription != null) {
            outerDescription.setVisibility(View.GONE);
        }
        title.setText(ROW_TITLE);
        value.setVisibility(View.VISIBLE);
        value.setText(ROW_VALUE);
        View.OnClickListener clickListener = v -> openExtra(activity);
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(clickListener);
        if (value.getParent() instanceof ViewGroup) {
            ViewGroup clickTarget = (ViewGroup) value.getParent();
            clickTarget.setClickable(true);
            clickTarget.setFocusable(true);
            clickTarget.setOnClickListener(clickListener);
        }
        int index = parent.indexOfChild(anchor) + 1;
        if (index < parent.getChildCount()
                && parent.getChildAt(index).getClass() == View.class) {
            // Skip the separator that follows the Advanced row.
            index++;
        }
        parent.addView(row, index);
    }

    private static void openExtra(Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        try {
            activity.startActivity(new Intent(activity, WarpExtraActivity.class));
        } catch (Throwable t) {
            Log.w(TAG, "Unable to open Extra settings", t);
        }
    }
}
