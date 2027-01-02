package me.toidicakhia.extension.locket.extra;

import android.content.Context;
import android.content.SharedPreferences;

import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.FeatureBoolSetting;
import me.toidicakhia.extension.locket.settings.LocketPreferences;

enum LocketTogglePair {
    GHOST(LocketSettings.GHOST_LOCKETS, LocketSettings.GHOST_CHAT, "locket_extra_ghost_last_targets"),
    REMINDERS(LocketSettings.STREAK_SILENCER, LocketSettings.DAILY_REMINDER_SILENCER,
            "locket_extra_reminders_last_targets");

    final FeatureBoolSetting first;
    final FeatureBoolSetting second;
    private final String lastTargetsKey;

    LocketTogglePair(FeatureBoolSetting first, FeatureBoolSetting second, String lastTargetsKey) {
        this.first = first;
        this.second = second;
        this.lastTargetsKey = lastTargetsKey;
    }

    int installed() {
        return (first.isApplied() ? 1 : 0) | (second.isApplied() ? 2 : 0);
    }

    int selected() {
        return installed() & ((first.get() ? 1 : 0) | (second.get() ? 2 : 0));
    }

    void setEnabled(Context host, boolean enabled) {
        int available = installed();
        int before = selected();
        if (available == 0 || enabled == (before != 0)) return;
        SharedPreferences prefs = LocketPreferences.getForWrite(host);
        if (prefs == null) return;
        int remembered = enabled ? prefs.getInt(lastTargetsKey, 0) & available : 0;
        write(prefs, available, before, enabled ? (remembered == 0 ? available : remembered) : 0);
    }

    void setTarget(Context host, int bit, boolean enabled) {
        int available = installed();
        if ((bit != 1 && bit != 2) || (available & bit) == 0) return;
        int before = selected();
        int after = enabled ? before | bit : before & ~bit;
        if (before == after) return;
        SharedPreferences prefs = LocketPreferences.getForWrite(host);
        if (prefs != null) write(prefs, bit, before, after);
    }

    private void write(SharedPreferences prefs, int targets, int before, int after) {
        SharedPreferences.Editor editor = prefs.edit();
        if ((targets & 1) != 0) editor.putBoolean(first.key(), (after & 1) != 0);
        if ((targets & 2) != 0) editor.putBoolean(second.key(), (after & 2) != 0);
        if (after == 0) editor.putInt(lastTargetsKey, before);
        editor.apply();
    }
}
