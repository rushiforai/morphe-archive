/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// shared-ui/src/main/java/app/zaxor/aurora/AuroraFlagLabDialog.java
// Java / Android API 26+ / Unified Aurora X0R v5.1 Hidden Features & Dynamic Flag Explorer UI

package app.zaxor.aurora;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Clean-room Aurora X0R v5.1 dialog for inspecting, toggling, and overriding hidden client
 * feature flags (MobileConfig, Phenotype, Remote Config, A/B experiments) and launching real
 * internal/developer Activities discovered in the installed APK.
 */
@SuppressWarnings("unused")
public final class AuroraFlagLabDialog {

    private static final int MAX_VISIBLE_ROWS = 120;

    private AuroraFlagLabDialog() {
    }

    public static void show(
            final Activity activity,
            final String appId,
            final String titleVi,
            final String titleEn,
            final int accentColor,
            final boolean vi,
            final List<AuroraFlagLabStore.FlagPreset> presets
    ) {
        if (activity == null || activity.isFinishing()) {
            return;
        }
        AuroraFlagLabStore.scanHostSharedPrefs(activity, appId);
        final List<String> internalActivities = AuroraFlagLabStore.findInternalActivities(activity);
        final float dp = activity.getResources().getDisplayMetrics().density;

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B0F17);
        root.setPadding((int) (14 * dp), (int) (14 * dp), (int) (14 * dp), (int) (14 * dp));

        // Title
        TextView title = new TextView(activity);
        title.setText(vi ? titleVi : titleEn);
        title.setTextColor(Color.WHITE);
        title.setTextSize(17f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        root.addView(title);

        final TextView statsView = new TextView(activity);
        statsView.setTextColor(0xFF94A3B8);
        statsView.setTextSize(12f);
        statsView.setPadding(0, (int) (3 * dp), 0, (int) (10 * dp));
        root.addView(statsView);

        // Search input
        final EditText searchInput = new EditText(activity);
        searchInput.setHint(vi ? "Tìm tên cờ, nguồn (MobileConfig/Phenotype)..." : "Search flag key or source...");
        searchInput.setHintTextColor(0xFF64748B);
        searchInput.setTextColor(Color.WHITE);
        searchInput.setTextSize(13f);
        searchInput.setSingleLine(true);
        GradientDrawable searchBg = new GradientDrawable();
        searchBg.setColor(0xFF151C2C);
        searchBg.setCornerRadius(10 * dp);
        searchBg.setStroke((int) Math.max(1f, dp), 0xFF26334D);
        searchInput.setBackground(searchBg);
        searchInput.setPadding((int) (12 * dp), (int) (8 * dp), (int) (12 * dp), (int) (8 * dp));
        root.addView(searchInput);

        // Filter row
        final int[] filterMode = {0}; // 0=All, 1=Curated, 2=Modified, 3=Bool, 4=Dev Activities
        LinearLayout filterRow = new LinearLayout(activity);
        filterRow.setOrientation(LinearLayout.HORIZONTAL);
        filterRow.setPadding(0, (int) (8 * dp), 0, (int) (8 * dp));
        root.addView(filterRow);

        final ScrollView scroll = new ScrollView(activity);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (360 * dp));
        scroll.setLayoutParams(scrollLp);
        final LinearLayout listContainer = new LinearLayout(activity);
        listContainer.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(listContainer);
        root.addView(scroll);

        final Runnable[] renderRef = new Runnable[1];
        final String[] labels = vi
                ? new String[]{"Tất cả", "Đề xuất", "Đã sửa", "Bool", "Dev (" + internalActivities.size() + ")"}
                : new String[]{"All", "Curated", "Modified", "Bool", "Dev (" + internalActivities.size() + ")"};
        final List<TextView> chips = new ArrayList<>();

        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            TextView chip = new TextView(activity);
            chip.setText(labels[i]);
            chip.setTextSize(11.5f);
            chip.setTypeface(Typeface.DEFAULT_BOLD);
            chip.setPadding((int) (10 * dp), (int) (5 * dp), (int) (10 * dp), (int) (5 * dp));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = (int) (6 * dp);
            chip.setLayoutParams(lp);
            chip.setOnClickListener(v -> {
                filterMode[0] = idx;
                styleChips(chips, idx, accentColor, dp);
                if (renderRef[0] != null) renderRef[0].run();
            });
            chips.add(chip);
            filterRow.addView(chip);
        }
        styleChips(chips, 0, accentColor, dp);

        renderRef[0] = () -> {
            listContainer.removeAllViews();
            String query = searchInput.getText() != null
                    ? searchInput.getText().toString().trim().toLowerCase(Locale.ROOT)
                    : "";
            List<AuroraFlagLabStore.FlagEntry> allFlags = AuroraFlagLabStore.listFlags(activity, appId, presets);
            int ovCount = AuroraFlagLabStore.overrideCount(activity, appId);
            int curatedCount = presets != null ? presets.size() : 0;
            statsView.setText(vi
                    ? (curatedCount + " cờ đề xuất • " + allFlags.size() + " cờ phát hiện • " + ovCount + " đang ghi đè")
                    : (curatedCount + " curated • " + allFlags.size() + " discovered • " + ovCount + " overridden"));

            if (filterMode[0] == 4) {
                renderDevActivities(activity, listContainer, internalActivities, query, accentColor, vi, dp);
                return;
            }

            // Show curated presets as friendly switches when in All (0) or Curated (1)
            if ((filterMode[0] == 0 || filterMode[0] == 1) && presets != null && !presets.isEmpty()) {
                TextView header = makeSectionHeader(activity,
                        vi ? "CỜ TÍNH NĂNG ẨN ĐỀ XUẤT (BẬT/TẮT LIVE)" : "CURATED HIDDEN FEATURE PRESETS (LIVE)",
                        accentColor, dp);
                listContainer.addView(header);
                for (final AuroraFlagLabStore.FlagPreset preset : presets) {
                    if (!query.isEmpty()
                            && !preset.key.toLowerCase(Locale.ROOT).contains(query)
                            && !preset.titleVi.toLowerCase(Locale.ROOT).contains(query)
                            && !preset.titleEn.toLowerCase(Locale.ROOT).contains(query)) {
                        continue;
                    }
                    addPresetRow(activity, listContainer, appId, preset, vi, dp, renderRef[0]);
                }
            }

            if (filterMode[0] == 1) {
                return;
            }

            TextView discHeader = makeSectionHeader(activity,
                    vi ? "CỜ ĐỘNG PHÁT HIỆN TRONG APP (CHẠM ĐỂ SỬA)" : "LIVE DISCOVERED FLAGS (TAP TO OVERRIDE)",
                    0xFF38BDF8, dp);
            listContainer.addView(discHeader);

            int shown = 0;
            for (final AuroraFlagLabStore.FlagEntry entry : allFlags) {
                if (filterMode[0] == 2 && !entry.modified) continue;
                if (filterMode[0] == 3 && entry.kind != AuroraFlagLabStore.ValueKind.BOOL) continue;
                if (!query.isEmpty()
                        && !entry.key.toLowerCase(Locale.ROOT).contains(query)
                        && !entry.source.toLowerCase(Locale.ROOT).contains(query)
                        && !entry.effectiveValue.toLowerCase(Locale.ROOT).contains(query)) {
                    continue;
                }
                if (shown >= MAX_VISIBLE_ROWS) {
                    TextView more = new TextView(activity);
                    more.setText(vi
                            ? "Đang giới hạn " + MAX_VISIBLE_ROWS + " dòng — hãy gõ từ khóa để lọc thêm."
                            : "Showing first " + MAX_VISIBLE_ROWS + " flags — type in search to narrow down.");
                    more.setTextColor(0xFF94A3B8);
                    more.setTextSize(11.5f);
                    more.setPadding((int) (4 * dp), (int) (8 * dp), (int) (4 * dp), (int) (8 * dp));
                    listContainer.addView(more);
                    break;
                }
                addFlagRow(activity, listContainer, appId, entry, accentColor, vi, dp, renderRef[0]);
                shown++;
            }

            if (shown == 0) {
                TextView empty = new TextView(activity);
                empty.setText(vi ? "Không tìm thấy cờ phù hợp." : "No matching flags found.");
                empty.setTextColor(0xFF64748B);
                empty.setTextSize(12.5f);
                empty.setPadding((int) (6 * dp), (int) (12 * dp), (int) (6 * dp), (int) (12 * dp));
                listContainer.addView(empty);
            }
        };

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (renderRef[0] != null) renderRef[0].run();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Bottom actions
        LinearLayout footer = new LinearLayout(activity);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setPadding(0, (int) (10 * dp), 0, 0);
        root.addView(footer);

        Button rescanBtn = makeFooterButton(activity, vi ? "Quét lại" : "Rescan", 0xFF1E293B, dp);
        rescanBtn.setOnClickListener(v -> {
            int n = AuroraFlagLabStore.scanHostSharedPrefs(activity, appId);
            if (renderRef[0] != null) renderRef[0].run();
            Toast.makeText(activity,
                    vi ? ("Đã quét " + n + " khóa cấu hình trong app") : ("Scanned " + n + " host config keys"),
                    Toast.LENGTH_SHORT).show();
        });
        footer.addView(rescanBtn);

        if (presets != null && !presets.isEmpty()) {
            Button enableAllBtn = makeFooterButton(activity, vi ? "Bật tất cả" : "Enable All", accentColor, dp);
            enableAllBtn.setOnClickListener(v -> {
                int enabled = AuroraFlagLabStore.enableAllPresets(activity, appId, presets);
                if (renderRef[0] != null) renderRef[0].run();
                Toast.makeText(activity,
                        vi ? ("Đã bật " + enabled + " cờ ẩn đề xuất") : ("Enabled " + enabled + " curated hidden flags"),
                        Toast.LENGTH_SHORT).show();
            });
            footer.addView(enableAllBtn);
        }

        Button resetBtn = makeFooterButton(activity, vi ? "Đặt lại tất cả" : "Reset All", 0xFF7F1D1D, dp);
        resetBtn.setOnClickListener(v -> {
            AuroraFlagLabStore.clearAllOverrides(activity, appId);
            if (renderRef[0] != null) renderRef[0].run();
            Toast.makeText(activity,
                    vi ? "Đã đặt lại toàn bộ cờ về mặc định" : "Reset all flag overrides to default",
                    Toast.LENGTH_SHORT).show();
        });
        footer.addView(resetBtn);

        renderRef[0].run();

        new AlertDialog.Builder(activity)
                .setView(root)
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void styleChips(List<TextView> chips, int selectedIdx, int accentColor, float dp) {
        for (int i = 0; i < chips.size(); i++) {
            TextView tv = chips.get(i);
            boolean sel = i == selectedIdx;
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(14 * dp);
            bg.setColor(sel ? accentColor : 0xFF1E293B);
            tv.setBackground(bg);
            tv.setTextColor(sel ? Color.WHITE : 0xFFCBD5E1);
        }
    }

    private static TextView makeSectionHeader(Activity activity, String text, int color, float dp) {
        TextView tv = new TextView(activity);
        tv.setText(text);
        tv.setTextColor(color);
        tv.setTextSize(11f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding((int) (2 * dp), (int) (10 * dp), (int) (2 * dp), (int) (6 * dp));
        return tv;
    }

    private static Button makeFooterButton(Activity activity, String label, int bgColor, float dp) {
        Button btn = new Button(activity);
        btn.setText(label);
        btn.setAllCaps(false);
        btn.setTextColor(Color.WHITE);
        btn.setTextSize(12.5f);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(bgColor);
        bg.setCornerRadius(10 * dp);
        btn.setBackground(bg);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = (int) (6 * dp);
        btn.setLayoutParams(lp);
        return btn;
    }

    private static void addPresetRow(
            final Activity activity,
            LinearLayout parent,
            final String appId,
            final AuroraFlagLabStore.FlagPreset preset,
            boolean vi,
            float dp,
            final Runnable onChanged
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xFF141B2A);
        bg.setCornerRadius(10 * dp);
        row.setBackground(bg);
        row.setPadding((int) (10 * dp), (int) (8 * dp), (int) (10 * dp), (int) (8 * dp));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = (int) (6 * dp);
        row.setLayoutParams(rlp);

        LinearLayout textCol = new LinearLayout(activity);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(activity);
        title.setText(vi ? preset.titleVi : preset.titleEn);
        title.setTextColor(Color.WHITE);
        title.setTextSize(13f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        textCol.addView(title);

        TextView desc = new TextView(activity);
        desc.setText((vi ? preset.descVi : preset.descEn) + "\n" + preset.key);
        desc.setTextColor(0xFF94A3B8);
        desc.setTextSize(11f);
        textCol.addView(desc);

        Switch sw = new Switch(activity);
        boolean active = AuroraFlagLabStore.isOverrideActive(activity, appId, preset.key);
        sw.setChecked(active);
        sw.setOnCheckedChangeListener((btn, checked) -> {
            if (checked) {
                AuroraFlagLabStore.setOverride(activity, appId, preset.key, preset.enabledValue, "curated", preset.kind);
            } else {
                AuroraFlagLabStore.clearOverride(activity, appId, preset.key);
            }
            if (onChanged != null) onChanged.run();
        });

        row.addView(textCol);
        row.addView(sw);
        parent.addView(row);
    }

    private static void addFlagRow(
            final Activity activity,
            LinearLayout parent,
            final String appId,
            final AuroraFlagLabStore.FlagEntry entry,
            int accentColor,
            final boolean vi,
            float dp,
            final Runnable onChanged
    ) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(entry.modified ? 0xFF1A253A : 0xFF111827);
        bg.setCornerRadius(9 * dp);
        if (entry.modified) {
            bg.setStroke((int) Math.max(1f, dp), accentColor);
        }
        row.setBackground(bg);
        row.setPadding((int) (10 * dp), (int) (7 * dp), (int) (10 * dp), (int) (7 * dp));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = (int) (5 * dp);
        row.setLayoutParams(rlp);

        TextView keyTv = new TextView(activity);
        keyTv.setText(entry.key);
        keyTv.setTextColor(entry.modified ? 0xFF38BDF8 : Color.WHITE);
        keyTv.setTextSize(12.5f);
        keyTv.setTypeface(Typeface.MONOSPACE);
        row.addView(keyTv);

        TextView metaTv = new TextView(activity);
        String valText = entry.effectiveValue + (entry.modified ? "  [OVERRIDDEN]" : "");
        metaTv.setText(entry.kind.name() + " • " + entry.source + " → " + valText);
        metaTv.setTextColor(entry.modified ? 0xFF4ADE80 : 0xFF94A3B8);
        metaTv.setTextSize(11f);
        row.addView(metaTv);

        row.setOnClickListener(v -> {
            if (entry.kind == AuroraFlagLabStore.ValueKind.BOOL) {
                boolean current = "true".equalsIgnoreCase(entry.effectiveValue) || "1".equals(entry.effectiveValue);
                AuroraFlagLabStore.setOverride(activity, appId, entry.key, Boolean.toString(!current), entry.source, entry.kind);
                if (onChanged != null) onChanged.run();
            } else {
                showEditValueDialog(activity, appId, entry, vi, onChanged);
            }
        });

        row.setOnLongClickListener(v -> {
            if (entry.modified) {
                AuroraFlagLabStore.clearOverride(activity, appId, entry.key);
                if (onChanged != null) onChanged.run();
                return true;
            }
            return false;
        });

        parent.addView(row);
    }

    private static void showEditValueDialog(
            final Activity activity,
            final String appId,
            final AuroraFlagLabStore.FlagEntry entry,
            boolean vi,
            final Runnable onChanged
    ) {
        final EditText input = new EditText(activity);
        input.setText(entry.effectiveValue);
        AlertDialog.Builder b = new AlertDialog.Builder(activity)
                .setTitle(entry.key)
                .setMessage((vi ? "Nguồn: " : "Source: ") + entry.source + "\n"
                        + (vi ? "Mặc định: " : "Base: ") + entry.baseValue)
                .setView(input)
                .setPositiveButton(vi ? "Lưu ghi đè" : "Save Override", (d, w) -> {
                    String val = input.getText() != null ? input.getText().toString() : "";
                    AuroraFlagLabStore.setOverride(activity, appId, entry.key, val, entry.source, entry.kind);
                    if (onChanged != null) onChanged.run();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null);
        if (entry.modified) {
            b.setNeutralButton(vi ? "Khôi phục gốc" : "Restore Default", (d, w) -> {
                AuroraFlagLabStore.clearOverride(activity, appId, entry.key);
                if (onChanged != null) onChanged.run();
            });
        }
        b.show();
    }

    private static void renderDevActivities(
            final Activity activity,
            LinearLayout parent,
            List<String> activities,
            String query,
            int accentColor,
            final boolean vi,
            float dp
    ) {
        if (activities.isEmpty()) {
            TextView empty = new TextView(activity);
            empty.setText(vi
                    ? "Bản phát hành Play Store của app này đã gỡ các Activity Developer nội bộ.\nBạn vẫn có thể ghi đè trực tiếp toàn bộ cờ ở tab Tất cả / Đề xuất!"
                    : "This Play Store release build stripped internal Developer Activities.\nYou can still override live flags directly in the All / Curated tabs!");
            empty.setTextColor(0xFF94A3B8);
            empty.setTextSize(12.5f);
            empty.setPadding((int) (4 * dp), (int) (10 * dp), (int) (4 * dp), (int) (10 * dp));
            parent.addView(empty);
            return;
        }
        for (final String cls : activities) {
            if (!query.isEmpty() && !cls.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.VERTICAL);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xFF141B2A);
            bg.setCornerRadius(10 * dp);
            bg.setStroke((int) Math.max(1f, dp), accentColor);
            row.setBackground(bg);
            row.setPadding((int) (10 * dp), (int) (8 * dp), (int) (10 * dp), (int) (8 * dp));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (6 * dp);
            row.setLayoutParams(lp);

            TextView tv = new TextView(activity);
            int dot = cls.lastIndexOf('.');
            tv.setText(dot >= 0 ? cls.substring(dot + 1) : cls);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(13f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            row.addView(tv);

            TextView full = new TextView(activity);
            full.setText(cls);
            full.setTextColor(0xFF94A3B8);
            full.setTextSize(10.5f);
            full.setTypeface(Typeface.MONOSPACE);
            row.addView(full);

            row.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent();
                    intent.setComponent(new ComponentName(activity.getPackageName(), cls));
                    activity.startActivity(intent);
                } catch (Throwable ex) {
                    Toast.makeText(activity,
                            (vi ? "Không mở được màn hình này: " : "Cannot launch activity: ") + ex.getClass().getSimpleName(),
                            Toast.LENGTH_SHORT).show();
                }
            });
            parent.addView(row);
        }
    }
}
