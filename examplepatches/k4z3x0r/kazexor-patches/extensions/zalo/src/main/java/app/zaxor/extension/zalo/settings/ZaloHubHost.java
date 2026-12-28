/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.settings;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraControlHub;
import app.zaxor.aurora.AuroraTokens;
import app.zaxor.extension.zalo.ui.ZaloUi;

/**
 * Feeds the shared Aurora hub with the rows ZaxorSettingsPage already built: each row (or linked
 * parent + children group) becomes one feature, keeping its own listeners and sub-controls.
 */
final class ZaloHubHost extends AuroraControlHub.Host {

    private final Activity activity;
    private final boolean darkMode;
    private final boolean vietnamese;
    private final List<View> cards = new ArrayList<>();
    private final List<AuroraControlHub.Section> sections = new ArrayList<>();
    private final List<AuroraControlHub.Feature> features = new ArrayList<>();
    private final Runnable reopen;
    private Runnable stateChanged;

    /** @param rows detached rows in page order: banners, then group headings and their rows */
    ZaloHubHost(Activity activity, boolean darkMode, boolean vietnamese, LinearLayout rows,
            List<View> cards, Runnable reopen) {
        this.activity = activity;
        this.darkMode = darkMode;
        this.vietnamese = vietnamese;
        this.cards.addAll(cards);
        this.reopen = reopen;

        String title = vietnamese ? "Chung" : "General";
        List<AuroraControlHub.Feature> group = new ArrayList<>();
        int index = 0;
        while (rows.getChildCount() > 0) {
            View child = rows.getChildAt(0);
            rows.removeViewAt(0);
            if (ZaloUi.GROUP_SPACER_TAG.equals(child.getTag())) continue;
            if (ZaloUi.GROUP_HEADING_TAG.equals(child.getTag())) {
                addSection(title, group);
                group = new ArrayList<>();
                TextView heading = firstText(child);
                if (heading != null) title = heading.getText().toString();
                continue;
            }
            TextView label = firstText(child);
            String name = label == null ? "" : label.getText().toString().split("\n", 2)[0];
            String id = label == null ? null : SettingsSearch.deriveFeatureId(label);
            AuroraControlHub.Feature feature = new AuroraControlHub.Feature(
                    id != null ? id : "zalo_row_" + index, name, "", child);
            index++;
            group.add(feature);
            features.add(feature);
        }
        addSection(title, group);
        ZaloUi.setToggleObserver(this::onToggled);
    }

    private void addSection(String title, List<AuroraControlHub.Feature> group) {
        if (!group.isEmpty()) {
            sections.add(new AuroraControlHub.Section("zalo_" + sections.size(), title, group));
        }
    }

    private static TextView firstText(View view) {
        if (view instanceof TextView && !(view instanceof CompoundButton)) {
            return ((TextView) view).getText().length() > 0 ? (TextView) view : null;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = firstText(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private static CompoundButton firstSwitch(View view) {
        if (view instanceof CompoundButton) return (CompoundButton) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                CompoundButton found = firstSwitch(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    private void onToggled(CompoundButton button) {
        for (AuroraControlHub.Feature feature : features) {
            View row = (View) feature.tag();
            for (ViewParent v = button.getParent(); v != null; v = v.getParent()) {
                if (v == row) {
                    AuroraConfig.recordRecent(activity, feature.id());
                    if (stateChanged != null) row.post(stateChanged);
                    return;
                }
            }
        }
    }

    @Override public AuroraTokens.BrandSpec brand() {
        return ZaloUi.brandSpec(activity);
    }

    @Override public AuroraTokens.AuroraPalette palette(Context context, AuroraConfig config,
            AuroraTokens.BrandSpec brand) {
        return ZaloUi.auroraPalette(context, darkMode);
    }

    @Override public List<AuroraControlHub.Section> sections() {
        return sections;
    }

    @Override public View customRow(AuroraControlHub.Feature feature) {
        return (View) feature.tag();
    }

    @Override public boolean isToggleable(AuroraControlHub.Feature feature) {
        return firstSwitch((View) feature.tag()) != null;
    }

    @Override public boolean isEnabled(AuroraControlHub.Feature feature) {
        CompoundButton toggle = firstSwitch((View) feature.tag());
        return toggle != null && toggle.isChecked();
    }

    /** Rows own their switches, so the hub never writes a value itself. */
    @Override public boolean setEnabled(AuroraControlHub.Feature feature, boolean enabled, Runnable rebuild) {
        return false;
    }

    @Override public boolean matches(AuroraControlHub.Feature feature, String query) {
        return SettingsSearch.matches(SettingsSearch.collectText((View) feature.tag()), query);
    }

    @Override public boolean isPaused() {
        return ZaxorPrefs.isMasterPaused(activity);
    }

    @Override public void setPaused(boolean paused, Runnable rebuild) {
        ZaxorPrefs.setMasterPaused(activity, paused);
    }

    /** Zalo switches are never bulk-enabled: several change privacy or lock behaviour. */
    @Override public boolean canEnableAll() {
        return false;
    }

    @Override public void setAllEnabled(boolean enabled) {
        for (AuroraControlHub.Feature feature : features) {
            ZaxorSettingsPage.uncheckAllSwitches((View) feature.tag());
        }
    }

    @Override public void requestAll(boolean enabled, Runnable rebuild) {
        ZaloUi.confirm(activity, darkMode,
                vietnamese ? "Tắt toàn bộ tính năng?" : "Turn off all switches?",
                vietnamese
                        ? "Tắt hết mọi công tắc tính năng đang bật. Không xóa lịch sử tin thu hồi hay dữ liệu cá nhân."
                        : "Switches off all active feature toggles. Preserves vaults and personal data.",
                vietnamese ? "Hủy" : "Cancel",
                vietnamese ? "Tắt hết" : "Turn off all",
                null,
                () -> {
                    setAllEnabled(false);
                    rebuild.run();
                });
    }

    @Override public void addCards(LinearLayout parent, AuroraTokens.AuroraPalette p, Runnable rebuild) {
        for (View card : cards) {
            if (card.getParent() instanceof ViewGroup) ((ViewGroup) card.getParent()).removeView(card);
            parent.addView(card);
        }
    }

    /** Rows carry the colours and language they were built with, so appearance changes reopen. */
    @Override public void appearanceChanged(Runnable rebuild) {
        reopen.run();
    }

    @Override public void onRendered(Runnable changed) {
        stateChanged = changed;
    }
}
