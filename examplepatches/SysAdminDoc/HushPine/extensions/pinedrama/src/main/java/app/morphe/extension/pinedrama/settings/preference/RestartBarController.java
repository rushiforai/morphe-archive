/*
 * Copyright 2026 HushPine contributors
 * https://github.com/SysAdminDoc/HushPine
 *
 * Built on icysymmetra/tiktok-patches-for-morphe (GPL-3.0).
 */
package app.morphe.extension.pinedrama.settings.preference;

import android.content.Context;
import android.preference.Preference;
import android.preference.PreferenceGroup;
import android.preference.PreferenceScreen;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import app.morphe.extension.pinedrama.settings.L10n;
import app.morphe.extension.shared.settings.preference.AbstractPreferenceFragment;

/**
 * Owns the pinned green "Tap to apply changes" restart bar and tracks which preference rows on
 * the current screen had their generic restart sentence swapped to "Restart pending.".
 */
@SuppressWarnings("deprecation")
final class RestartBarController {
    private FrameLayout restartSlot;
    private TextView restartButton;
    /** Rows on this page whose sentence was swapped for "Restart pending.", to swap back. */
    private final Set<Preference> pendingSummaries =
            Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Builds the pinned restart bar container under the preference list, hidden until a
     * restart-gated setting differs from the value PineDrama started with.
     */
    View createSlot(Context context) {
        restartSlot = new FrameLayout(context);
        restartSlot.setBackgroundColor(SettingsUi.background());
        restartSlot.setClipToPadding(false);
        int side = SettingsUi.dp(context, ScreenColors.CARD_SIDE_DP);
        int ends = SettingsUi.dp(context, 10);
        restartSlot.setPaddingRelative(side, ends, side, ends);
        restartButton = RestartPendingPreference.button(context,
                view -> RestartPendingPreference.restart(view.getContext()));
        restartSlot.addView(restartButton, new FrameLayout.LayoutParams(-1, -2));
        restartSlot.setVisibility(restartPendingKeys().isEmpty() ? View.GONE : View.VISIBLE);
        return restartSlot;
    }

    /** Whether the restart button is currently visible at the bottom of the screen. */
    boolean isShown() {
        return restartSlot != null && restartSlot.getVisibility() == View.VISIBLE;
    }

    /** Lets go of the page's views as it goes; the next page builds its own. */
    void forgetViews() {
        restartSlot = null;
        restartButton = null;
    }

    void clearSummaries() {
        pendingSummaries.clear();
    }

    void removeSummary(Preference row) {
        pendingSummaries.remove(row);
    }

    /**
     * Shows the green button while a restart is owed and hides it when nothing is, and swaps the
     * generic restart sentence on owed rows for "Restart pending." (and back when reverted).
     */
    void refresh(PreferenceScreen screen, Context context) {
        if (screen == null || context == null) return;
        List<String> owedKeys = restartPendingKeys();
        boolean owed = !owedKeys.isEmpty();
        if (restartSlot != null) restartSlot.setVisibility(owed ? View.VISIBLE : View.GONE);
        if (owed && restartButton != null) RestartPendingPreference.refresh(restartButton);

        String generic = L10n.t(context, TogglePreference.RESTART_SENTENCE);
        // The sentence it replaces ends in a full stop and sits inside prose ("... Restart
        // pending. If the old layout is still there, unfold again."), so this keeps one.
        String pending = L10n.t(context, "Restart pending") + ".";
        for (Preference row : allRows(screen)) {
            if (!owedKeys.contains(row.getKey())) continue;
            CharSequence summary = row == null ? null : row.getSummary();
            if (summary == null || !summary.toString().contains(generic)) continue;
            row.setSummary(summary.toString().replace(generic, pending));
            pendingSummaries.add(row);
        }
        // A switch flipped back owes nothing, so its row says what it said before.
        for (Preference row : new ArrayList<>(pendingSummaries)) {
            if (owedKeys.contains(row.getKey())) continue;
            pendingSummaries.remove(row);
            CharSequence summary = row == null ? null : row.getSummary();
            if (summary == null || !summary.toString().contains(pending)) continue;
            row.setSummary(summary.toString().replace(pending, generic));
        }
    }

    static List<String> restartPendingKeys() {
        synchronized (AbstractPreferenceFragment.restartPending) {
            return new ArrayList<>(AbstractPreferenceFragment.restartPending);
        }
    }

    static List<Preference> allRows(PreferenceGroup group) {
        List<Preference> rows = new ArrayList<>();
        for (int index = 0; index < group.getPreferenceCount(); index++) {
            Preference row = group.getPreference(index);
            rows.add(row);
            if (row instanceof PreferenceGroup) rows.addAll(allRows((PreferenceGroup) row));
        }
        return rows;
    }
}
