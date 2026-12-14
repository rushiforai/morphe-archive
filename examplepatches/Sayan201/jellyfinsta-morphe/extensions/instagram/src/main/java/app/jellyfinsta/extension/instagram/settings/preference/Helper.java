/*
 * Copyright (C) 2026 Jellyfinsta / piko <https://github.com/Sayan201/jellyfinsta-morphe>
 *
 * See the included NOTICE file for GPLv3 §7(b) terms that apply to this code.
 */

package app.jellyfinsta.extension.instagram.settings.preference;

import android.app.Activity;
import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceScreen;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import app.jellyfinsta.extension.instagram.patches.navigation.LiquidGlassDock;
import app.jellyfinsta.extension.instagram.settings.BooleanSetting;
import app.jellyfinsta.extension.instagram.settings.Settings;
import app.jellyfinsta.extension.instagram.settings.SettingsRestart;
import app.jellyfinsta.extension.instagram.settings.SharedPref;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.ButtonPref;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.CategoryPref;
import app.jellyfinsta.extension.instagram.settings.preference.widgets.SwitchPref;
import app.morphe.extension.shared.Logger;

public final class Helper {
    private final Context context;
    private final Map<Preference, BooleanSupplier> availabilityConditions = new LinkedHashMap<>();

    public Helper(Context context) {
        this.context = context;
    }

    public Preference availableWhen(Preference preference, BooleanSupplier condition) {
        availabilityConditions.put(preference, condition);
        updateAvailability(preference, condition.getAsBoolean());
        return preference;
    }

    public void updateDependencies(PreferenceScreen screen) {
        if (screen == null) return;
        for (Map.Entry<Preference, BooleanSupplier> entry : availabilityConditions.entrySet()) {
            Preference preference = entry.getKey();
            if (screen.findPreference(preference.getKey()) == preference) {
                updateAvailability(preference, entry.getValue().getAsBoolean());
            }
        }
    }

    private static void updateAvailability(Preference preference, boolean enabled) {
        if (preference instanceof SwitchPref) {
            ((SwitchPref) preference).setSwitchInteractionEnabled(enabled);
        } else {
            preference.setEnabled(enabled);
        }
    }

    public Preference switchPreference(String title, String summary, BooleanSetting setting) {
        SwitchPref preference = new SwitchPref(context);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setKey(setting.key);
        preference.setDefaultValue(setting.defaultValue);
        return preference;
    }

    public Preference buttonPreference(String title, String summary, String key) {
        ButtonPref preference = new ButtonPref(context);
        preference.setTitle(title);
        preference.setSummary(summary);
        preference.setKey(key);
        return preference;
    }

    public Preference categoryPreference(String title, String summary, String key) {
        CategoryPref cat = new CategoryPref(context);
        cat.setTitle(title);
        if (key != null) {
            cat.setKey(key);
        }
        return cat;
    }

    public boolean setValue(Preference preference, Object newValue) {
        String key = preference.getKey();
        if (key == null) return false;

        try {
            if (preference instanceof SwitchPref) {
                boolean next = Boolean.TRUE.equals(newValue);
                BooleanSetting target = settingForKey(key);
                boolean previous = target != null ? SharedPref.getBooleanPref(target) : !next;
                SharedPref.setBooleanPref(key, next);
                SettingsRestart.markChanged(key, previous, next);
                if (key.equals(Settings.LIQUID_GLASS_DOCK.key)
                        || key.equals(Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key)
                        || key.equals(Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key)) {
                    LiquidGlassDock.refreshAllControllers();
                }
                if (context instanceof Activity) {
                    app.jellyfinsta.extension.instagram.settings.SettingsActivity.refreshDependencies((Activity) context);
                }
                return true;
            }
        } catch (Exception e) {
            Logger.printException(() -> "Error setting preference " + key, e);
        }
        return false;
    }

    private static BooleanSetting settingForKey(String key) {
        if (Settings.LIQUID_GLASS_DOCK.key.equals(key)) return Settings.LIQUID_GLASS_DOCK;
        if (Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE.key.equals(key)) return Settings.LIQUID_GLASS_DOCK_EDGE_TO_EDGE;
        if (Settings.LIQUID_GLASS_DOCK_REELS_LIFT.key.equals(key)) return Settings.LIQUID_GLASS_DOCK_REELS_LIFT;
        if (Settings.PREVIEW_CHATS.key.equals(key)) return Settings.PREVIEW_CHATS;
        if (Settings.PREVIEW_CHATS_REPLY.key.equals(key)) return Settings.PREVIEW_CHATS_REPLY;
        if (Settings.PREVIEW_CHATS_MARK_READ.key.equals(key)) return Settings.PREVIEW_CHATS_MARK_READ;
        if (Settings.PREVIEW_CHATS_TIMESTAMPS.key.equals(key)) return Settings.PREVIEW_CHATS_TIMESTAMPS;
        if (Settings.PREVIEW_CHATS_HIDE_ACTION_LOGS.key.equals(key)) return Settings.PREVIEW_CHATS_HIDE_ACTION_LOGS;
        if (Settings.PREVIEW_CHATS_MENU_PLACEMENT.key.equals(key)) return Settings.PREVIEW_CHATS_MENU_PLACEMENT;
        return null;
    }
}
